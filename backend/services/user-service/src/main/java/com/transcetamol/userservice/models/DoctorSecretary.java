package com.transcetamol.userservice.models;

import com.transcetamol.userservice.models.enums.DoctorSecretaryStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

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

    public DoctorSecretary() {
    }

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

    public UUID getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(UUID doctorId) {
        this.doctorId = doctorId;
    }

    public UUID getSecretaryId() {
        return secretaryId;
    }

    public void setSecretaryId(UUID secretaryId) {
        this.secretaryId = secretaryId;
    }

    public DoctorSecretaryStatus getStatus() {
        return status;
    }

    public void setStatus(DoctorSecretaryStatus status) {
        this.status = status;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(LocalDateTime endedAt) {
        this.endedAt = endedAt;
    }
}
