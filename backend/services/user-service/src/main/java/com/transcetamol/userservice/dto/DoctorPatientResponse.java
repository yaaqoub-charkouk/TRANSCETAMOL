package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.DoctorPatientStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class DoctorPatientResponse {

    private UUID doctorId;
    private UUID patientId;
    private String patientFirstname;
    private String patientLastname;
    private Boolean primaryDoctor;
    private DoctorPatientStatus status;
    private LocalDateTime assignedAt;

    public DoctorPatientResponse() {
    }

    public DoctorPatientResponse(UUID doctorId, UUID patientId, String patientFirstname,
                                 String patientLastname, Boolean primaryDoctor,
                                 DoctorPatientStatus status, LocalDateTime assignedAt) {
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.patientFirstname = patientFirstname;
        this.patientLastname = patientLastname;
        this.primaryDoctor = primaryDoctor;
        this.status = status;
        this.assignedAt = assignedAt;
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
}
