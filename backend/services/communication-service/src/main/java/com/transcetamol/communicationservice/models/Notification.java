package com.transcetamol.communicationservice.models;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "notification_id", updatable = false)
    private UUID notificationId;

    @Column(name = "recipient_id", nullable = false, updatable = false)
    private UUID recipientId;

    @Column(name = "producer_id", nullable = false, updatable = false, length = 128)
    private String producerId;

    @Column(name = "event_id", nullable = false, updatable = false)
    private UUID eventId;

    @Column(nullable = false, updatable = false, length = 100)
    private String type;

    @Column(nullable = false, updatable = false, length = 255)
    private String title;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "read_at")
    private Instant readAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", updatable = false, length = 32)
    private NotificationTargetType targetType;

    @Column(name = "target_id", updatable = false)
    private UUID targetId;

    public Notification(UUID recipientId, String producerId, UUID eventId, String type,
                        String title, NotificationTargetType targetType, UUID targetId) {
        this.recipientId = java.util.Objects.requireNonNull(recipientId, "recipientId");
        this.eventId = java.util.Objects.requireNonNull(eventId, "eventId");
        this.producerId = requireText(producerId, 128, "producerId");
        this.type = requireText(type, 100, "type");
        this.title = requireText(title, 255, "title");
        if ((targetType == null) != (targetId == null)) {
            throw new IllegalArgumentException("targetType and targetId must both be present or both absent");
        }
        this.targetType = targetType;
        this.targetId = targetId;
    }

    @PrePersist
    void initialize() {
        createdAt = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
    }

    private static String requireText(String value, int maxLength, String field) {
        if (value == null || value.isBlank() || value.length() > maxLength) {
            throw new IllegalArgumentException(field + " must contain 1 to " + maxLength + " characters");
        }
        return value;
    }
}
