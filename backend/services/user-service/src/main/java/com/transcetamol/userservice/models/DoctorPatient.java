package com.transcetamol.userservice.models;

import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import com.transcetamol.userservice.models.enums.FriendshipStatus;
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
@Table(name = "doctor_patients", indexes = {
    @Index(name = "idx_dp_patient_id", columnList = "patient_id")
})
@IdClass(DoctorPatientId.class)
public class DoctorPatient {

    @Id
    @Column(name = "doctor_id")
    private UUID doctorId;

    @Id
    @Column(name = "patient_id")
    private UUID patientId;

    @Column(name = "care_established", nullable = false)
    private boolean careEstablished;

    @Column(name = "primary_doctor", nullable = false)
    private Boolean primaryDoctor = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "friendship_status", nullable = false)
    private FriendshipStatus friendshipStatus = FriendshipStatus.NONE;

    @Enumerated(EnumType.STRING)
    @Column
    private DoctorPatientStatus status;

    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    public DoctorPatient(UUID doctorId, UUID patientId, Boolean primaryDoctor,
                         DoctorPatientStatus status, LocalDateTime endedAt) {
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.primaryDoctor = primaryDoctor;
        this.status = status;
        this.endedAt = endedAt;
    }

    @PrePersist
    protected void onCreate() {
        if (status != null && assignedAt == null) this.assignedAt = LocalDateTime.now();
    }
}
