package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.DoctorSecretaryStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class DoctorSecretaryResponse {

    private UUID doctorId;
    private UUID secretaryId;
    private String secretaryFirstname;
    private String secretaryLastname;
    private DoctorSecretaryStatus status;
    private LocalDateTime assignedAt;

    public DoctorSecretaryResponse() {
    }

    public DoctorSecretaryResponse(UUID doctorId, UUID secretaryId, String secretaryFirstname,
                                   String secretaryLastname, DoctorSecretaryStatus status,
                                   LocalDateTime assignedAt) {
        this.doctorId = doctorId;
        this.secretaryId = secretaryId;
        this.secretaryFirstname = secretaryFirstname;
        this.secretaryLastname = secretaryLastname;
        this.status = status;
        this.assignedAt = assignedAt;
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

    public String getSecretaryFirstname() {
        return secretaryFirstname;
    }

    public void setSecretaryFirstname(String secretaryFirstname) {
        this.secretaryFirstname = secretaryFirstname;
    }

    public String getSecretaryLastname() {
        return secretaryLastname;
    }

    public void setSecretaryLastname(String secretaryLastname) {
        this.secretaryLastname = secretaryLastname;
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
}
