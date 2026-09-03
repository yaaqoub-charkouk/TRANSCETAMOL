package com.transcetamol.doctorverificationservice.models;

import com.transcetamol.doctorverificationservice.models.enums.ChangeActorType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "verification_audit_events", indexes = {
    @Index(name = "idx_audit_events_case", columnList = "case_id, created_at"),
    @Index(name = "idx_audit_events_application", columnList = "application_id, created_at")
})
public class VerificationAuditEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "case_id")
    private UUID caseId;

    @Column(name = "application_id")
    private UUID applicationId;

    @Column(name = "action", nullable = false, length = 64)
    private String action;

    @Enumerated(EnumType.STRING)
    @Column(name = "actor_type", nullable = false, length = 32)
    private ChangeActorType actorType;

    @Column(name = "actor_user_id")
    private UUID actorUserId;

    @Column(name = "reason", length = 2000)
    private String reason;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata;

    @Column(name = "correlation_id")
    private UUID correlationId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
}