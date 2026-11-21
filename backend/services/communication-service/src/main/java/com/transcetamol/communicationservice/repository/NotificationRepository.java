package com.transcetamol.communicationservice.repository;

import com.transcetamol.communicationservice.models.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    Optional<Notification> findByProducerIdAndEventIdAndRecipientId(String producerId, UUID eventId, UUID recipientId);

    Optional<Notification> findByNotificationIdAndRecipientId(UUID notificationId, UUID recipientId);

    Page<Notification> findByRecipientIdOrderByCreatedAtDescNotificationIdDesc(UUID recipientId, Pageable pageable);

    List<Notification> findTop5ByRecipientIdOrderByCreatedAtDescNotificationIdDesc(UUID recipientId);

    long countByRecipientIdAndReadAtIsNull(UUID recipientId);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        update Notification n set n.readAt = :readAt
        where n.notificationId = :notificationId
          and n.recipientId = :recipientId
          and n.readAt is null
        """)
    int markReadIfUnread(@Param("notificationId") UUID notificationId,
                         @Param("recipientId") UUID recipientId,
                         @Param("readAt") Instant readAt);
}
