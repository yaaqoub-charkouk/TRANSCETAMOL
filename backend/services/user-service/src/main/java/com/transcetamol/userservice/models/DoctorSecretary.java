package com.transcetamol.userservice.models;

import com.transcetamol.userservice.models.enums.DoctorSecretaryStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "doctor_secretaries", indexes = {
    @Index(name = "idx_ds_secretary_id", columnList = "secretary_id")
})
@IdClass(DoctorSecretaryId.class)
public class DoctorSecretary {

    @Id
    @Column(name = "doctor_id")
    private UUID doctorId;

    @Id
    @Column(name = "secretary_id")
    private UUID secretaryId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DoctorSecretaryStatus status;

    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    public DoctorSecretary(UUID doctorId, UUID secretaryId, DoctorSecretaryStatus status,
                           LocalDateTime endedAt) {
        this.doctorId = doctorId;
        this.secretaryId = secretaryId;
        this.status = status;
        this.endedAt = endedAt;
    }

    @PrePersist
    protected void onCreate() {
        this.assignedAt = LocalDateTime.now();
    }
}
