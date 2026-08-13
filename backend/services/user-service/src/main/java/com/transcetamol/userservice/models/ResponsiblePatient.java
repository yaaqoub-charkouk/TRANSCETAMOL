package com.transcetamol.userservice.models;

import com.transcetamol.userservice.models.enums.ResponsibleRelationship;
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
}
