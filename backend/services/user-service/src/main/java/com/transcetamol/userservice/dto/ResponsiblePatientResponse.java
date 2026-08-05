package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.ResponsibleRelationship;

import java.time.LocalDateTime;
import java.util.UUID;

public class ResponsiblePatientResponse {

    private UUID responsibleId;
    private UUID patientId;
    private String patientFirstname;
    private String patientLastname;
    private ResponsibleRelationship relationship;
    private LocalDateTime assignedAt;

    public ResponsiblePatientResponse() {
    }

    public ResponsiblePatientResponse(UUID responsibleId, UUID patientId, String patientFirstname,
                                      String patientLastname, ResponsibleRelationship relationship,
                                      LocalDateTime assignedAt) {
        this.responsibleId = responsibleId;
        this.patientId = patientId;
        this.patientFirstname = patientFirstname;
        this.patientLastname = patientLastname;
        this.relationship = relationship;
        this.assignedAt = assignedAt;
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

    public String getPatientFirstname() {
        return patientFirstname;
    }

    public void setPatientFirstname(String patientFirstname) {
        this.patientFirstname = patientFirstname;
    }

    public String getPatientLastname() {
        return patientLastname;
    }

    public void setPatientLastname(String patientLastname) {
        this.patientLastname = patientLastname;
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
