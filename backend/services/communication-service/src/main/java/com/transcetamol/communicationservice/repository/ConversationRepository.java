package com.transcetamol.communicationservice.repository;

import com.transcetamol.communicationservice.models.Conversation;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    Optional<Conversation> findByConversationKey(String key);

    @Query("""
        select c
        from Conversation c
        where c.id in (
            select p.conversationId
            from ConversationParticipant p
            where p.userId = :userId
        )
        """)
    Page<Conversation> findForUser(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
        select c
        from Conversation c
        where c.type = com.transcetamol.communicationservice.models.ConversationType.DOCTOR_PATIENT
          and c.id in (
              select p.conversationId
              from ConversationParticipant p
              where p.userId = :userId
          )
        order by c.updatedAt desc, c.id desc
        """)
    List<Conversation> findDoctorPatientForUser(@Param("userId") UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select c
        from Conversation c
        where c.id = :id
        """)
    Optional<Conversation> lockById(@Param("id") UUID id);
}
