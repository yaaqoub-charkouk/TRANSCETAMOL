package com.transcetamol.communicationservice.repository;

import com.transcetamol.communicationservice.models.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
    // Use the same timestamp/ID ordering as message history, including timestamp ties.
    @Query("""
        select m from Message m
        where m.conversationId in :conversationIds
          and not exists (
              select newer.id from Message newer
              where newer.conversationId = m.conversationId
                and (newer.createdAt > m.createdAt
                     or (newer.createdAt = m.createdAt and newer.id > m.id))
          )
        """)
    List<Message> findLastMessages(@Param("conversationIds") List<UUID> conversationIds);

    interface UnreadCount {
        UUID getConversationId();
        long getTotal();
    }

    @Query("""
        select m.conversationId as conversationId, count(m) as total
        from Message m
        where m.conversationId in :conversationIds
          and m.readAt is null
          and (m.senderId is null or m.senderId <> :reader)
        group by m.conversationId
        """)
    List<UnreadCount> countUnreadByConversation(
            @Param("conversationIds") List<UUID> conversationIds,
            @Param("reader") UUID reader);

    @Query("""
        select count(m)
        from Message m
        where m.readAt is null
          and m.senderType = com.transcetamol.communicationservice.models.SenderType.USER
          and m.senderId <> :patientId
          and m.conversation.type = com.transcetamol.communicationservice.models.ConversationType.DOCTOR_PATIENT
          and exists (
              select p.userId from ConversationParticipant p
              where p.conversationId = m.conversationId
                and p.userId = :patientId
                and p.role = com.transcetamol.communicationservice.models.ParticipantRole.PATIENT
          )
          and exists (
              select d.userId from ConversationParticipant d
              where d.conversationId = m.conversationId
                and d.userId = m.senderId
                and d.role = com.transcetamol.communicationservice.models.ParticipantRole.DOCTOR
          )
        """)
    long countUnreadDoctorMessagesForPatient(@Param("patientId") UUID patientId);

    Page<Message> findByConversationId(UUID conversationId, Pageable pageable);

    Optional<Message> findByIdAndConversationId(UUID id, UUID conversationId);

    // Capture exactly which incoming messages will change, for the live receipt.
    @Query("""
        select m.id from Message m
        where m.conversationId = :conversationId
          and m.readAt is null
          and (m.senderId is null or m.senderId <> :reader)
          and (m.createdAt < :cutoff
               or (m.createdAt = :cutoff and (:lastId is null or m.id <= :lastId)))
        """)
    List<UUID> findIncomingUnreadIds(@Param("conversationId") UUID conversationId,
                                    @Param("reader") UUID reader,
                                    @Param("cutoff") Instant cutoff,
                                    @Param("lastId") UUID lastId);

    @Modifying
    @Query("""
    update Message m
    set m.readAt = :readAt
    where m.conversationId = :conversationId
      and m.readAt is null
      and (m.senderId is null or m.senderId <> :reader)
      and m.createdAt <= :cutoff
    """)
    int markIncomingRead(
            @Param("conversationId") UUID conversationId,
            @Param("reader") UUID reader,
            @Param("cutoff") Instant cutoff,
            @Param("readAt") Instant readAt
    );
    @Modifying
    @Query("""
        update Message m
        set m.readAt = :readAt
        where m.conversationId = :conversationId
          and m.readAt is null
          and (m.senderId is null or m.senderId <> :reader)
          and (
              m.createdAt < :cutoff
              or (m.createdAt = :cutoff and m.id <= :lastId)
          )
        """)
    int markIncomingReadThrough(
            @Param("conversationId") UUID conversationId,
            @Param("reader") UUID reader,
            @Param("cutoff") Instant cutoff,
            @Param("lastId") UUID lastId,
            @Param("readAt") Instant readAt
    );
}
