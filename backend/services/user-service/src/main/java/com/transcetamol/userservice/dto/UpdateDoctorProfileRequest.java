package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.ConsultationMode;

import java.util.UUID;

public class UpdateDoctorProfileRequest {

    private UUID specialtyId;
    private Integer yearsExperience;
    private String biography;
    private String officeAddress;
    private ConsultationMode consultationMode;

    public UpdateDoctorProfileRequest() {
    }

    public UpdateDoctorProfileRequest(UUID specialtyId, Integer yearsExperience, String biography,
                                      String officeAddress, ConsultationMode consultationMode) {
        this.specialtyId = specialtyId;
        this.yearsExperience = yearsExperience;
        this.biography = biography;
        this.officeAddress = officeAddress;
        this.consultationMode = consultationMode;
    }

    public UUID getSpecialtyId() {
        return specialtyId;
    }

    public void setSpecialtyId(UUID specialtyId) {
        this.specialtyId = specialtyId;
    }

    public Integer getYearsExperience() {
        return yearsExperience;
    }

    public void setYearsExperience(Integer yearsExperience) {
        this.yearsExperience = yearsExperience;
    }

    public String getBiography() {
        return biography;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }

    public String getOfficeAddress() {
        return officeAddress;
    }

    public void setOfficeAddress(String officeAddress) {
        this.officeAddress = officeAddress;
    }

    public ConsultationMode getConsultationMode() {
        return consultationMode;
    }

    public void setConsultationMode(ConsultationMode consultationMode) {
        this.consultationMode = consultationMode;
    }
}
