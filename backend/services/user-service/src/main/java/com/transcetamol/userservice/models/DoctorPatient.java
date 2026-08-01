package com.transcetamol.userservice.models;

import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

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

    @Column(name = "primary_doctor", nullable = false)
    private Boolean primaryDoctor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DoctorPatientStatus status;

    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    public DoctorPatient() {
    }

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
        this.assignedAt = LocalDateTime.now();
    }

    public UUID getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(UUID doctorId) {
        this.doctorId = doctorId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public Boolean getPrimaryDoctor() {
        return primaryDoctor;
    }

    public void setPrimaryDoctor(Boolean primaryDoctor) {
        this.primaryDoctor = primaryDoctor;
    }

    public DoctorPatientStatus getStatus() {
        return status;
    }

    public void setStatus(DoctorPatientStatus status) {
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
