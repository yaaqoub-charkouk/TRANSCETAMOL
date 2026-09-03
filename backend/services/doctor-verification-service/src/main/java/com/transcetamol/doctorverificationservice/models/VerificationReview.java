package com.transcetamol.doctorverificationservice.models;

import com.transcetamol.doctorverificationservice.models.enums.VerificationDecision;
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
@Table(name = "verification_reviews", indexes = {
    @Index(name = "uq_verification_reviews_application", columnList = "application_id", unique = true)
})
public class VerificationReview {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "application_id", nullable = false)
    private UUID applicationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision", nullable = false, length = 32)
    private VerificationDecision decision;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "reviewed_by_user_id", nullable = false)
    private UUID reviewedByUserId;

    @Column(name = "reviewed_at", nullable = false)
    private Instant reviewedAt;

    @PrePersist
    protected void onCreate() {
        this.reviewedAt = Instant.now();
    }
}