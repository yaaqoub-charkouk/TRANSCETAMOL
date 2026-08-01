package com.transcetamol.userservice.models;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class ResponsiblePatientId implements Serializable {

    private UUID responsibleId;
    private UUID patientId;

    public ResponsiblePatientId() {
    }

    public ResponsiblePatientId(UUID responsibleId, UUID patientId) {
        this.responsibleId = responsibleId;
        this.patientId = patientId;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ResponsiblePatientId that = (ResponsiblePatientId) o;
        return Objects.equals(responsibleId, that.responsibleId) && Objects.equals(patientId, that.patientId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(responsibleId, patientId);
    }
}
