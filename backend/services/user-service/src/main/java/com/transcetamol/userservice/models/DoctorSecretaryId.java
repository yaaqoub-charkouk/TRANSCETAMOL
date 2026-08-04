package com.transcetamol.userservice.models;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class DoctorSecretaryId implements Serializable {

    private UUID doctorId;
    private UUID secretaryId;

    public DoctorSecretaryId() {
    }

    public DoctorSecretaryId(UUID doctorId, UUID secretaryId) {
        this.doctorId = doctorId;
        this.secretaryId = secretaryId;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DoctorSecretaryId that = (DoctorSecretaryId) o;
        return Objects.equals(doctorId, that.doctorId) && Objects.equals(secretaryId, that.secretaryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(doctorId, secretaryId);
    }
}
