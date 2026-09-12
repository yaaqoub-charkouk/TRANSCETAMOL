package com.transcetamol.doctorverificationservice.models;

import com.transcetamol.doctorverificationservice.models.enums.ChangeActorType;
import com.transcetamol.doctorverificationservice.models.enums.DoctorVerificationStatus;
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
@Table(name = "verification_status_history", indexes = {
    @Index(name = "idx_status_history_doctor", columnList = "doctor_verification_id, created_at")
})
public class VerificationStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "doctor_verification_id", nullable = false)
    private UUID doctorVerificationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 32)
    private DoctorVerificationStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 32)
    private DoctorVerificationStatus newStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "actor_type", nullable = false, length = 32)
    private ChangeActorType actorType;

    @Column(name = "actor_user_id")
    private UUID actorUserId;

    @Column(name = "reason", length = 2000)
    private String reason;

    @Column(name = "source_application_id")
    private UUID sourceApplicationId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
}