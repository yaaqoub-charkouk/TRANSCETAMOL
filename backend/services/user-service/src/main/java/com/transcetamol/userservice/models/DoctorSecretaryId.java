package com.transcetamol.userservice.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DoctorSecretaryId implements Serializable {

    private UUID doctorId;
    private UUID secretaryId;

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
