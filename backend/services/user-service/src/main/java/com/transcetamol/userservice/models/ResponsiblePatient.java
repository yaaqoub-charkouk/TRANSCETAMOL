package com.transcetamol.userservice.models;

import com.transcetamol.userservice.models.enums.ResponsibleRelationship;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "responsible_patients", indexes = {
    @Index(name = "idx_rp_patient_id", columnList = "patient_id")
})
@IdClass(ResponsiblePatientId.class)
public class ResponsiblePatient {

    @Id
    @Column(name = "responsible_id")
    private UUID responsibleId;

    @Id
    @Column(name = "patient_id")
    private UUID patientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResponsibleRelationship relationship;

    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;

    public ResponsiblePatient() {
    }

    public ResponsiblePatient(UUID responsibleId, UUID patientId,
                              ResponsibleRelationship relationship) {
        this.responsibleId = responsibleId;
        this.patientId = patientId;
        this.relationship = relationship;
    }

    @PrePersist
    protected void onCreate() {
        this.assignedAt = LocalDateTime.now();
    }

    public UUID getResponsibleId() {
        return responsibleId;
    }

    public void setResponsibleId(UUID responsibleId) {
        this.responsibleId = responsibleId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public ResponsibleRelationship getRelationship() {
        return relationship;
    }

    public void setRelationship(ResponsibleRelationship relationship) {
        this.relationship = relationship;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }
}
