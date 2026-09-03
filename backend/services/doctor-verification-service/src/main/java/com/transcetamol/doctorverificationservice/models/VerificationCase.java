package com.transcetamol.doctorverificationservice.models;

import com.transcetamol.doctorverificationservice.models.enums.VerificationCaseStatus;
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
@Table(name = "verification_cases", indexes = {
    @Index(name = "idx_verification_cases_doctor", columnList = "doctor_user_id")
})
public class VerificationCase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "doctor_user_id", nullable = false)
    private UUID doctorUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private VerificationCaseStatus status = VerificationCaseStatus.OPEN;

    @Column(name = "current_revision_number", nullable = false)
    private Integer currentRevisionNumber = 1;

    @Column(name = "opened_at", nullable = false, updatable = false)
    private Instant openedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Version
    @Column(name = "version")
    private Long version;

    @PrePersist
    protected void onCreate() {
        this.openedAt = Instant.now();
        if (this.status == null) {
            this.status = VerificationCaseStatus.OPEN;
        }
        if (this.currentRevisionNumber == null) {
            this.currentRevisionNumber = 1;
        }
    }
}