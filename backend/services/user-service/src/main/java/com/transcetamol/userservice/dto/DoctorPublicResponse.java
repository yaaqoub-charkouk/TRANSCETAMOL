package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.ConsultationMode;

import java.util.UUID;

public class DoctorPublicResponse {

    private UUID id;
    private UUID userId;
    private String firstname;
    private String lastname;
    private String specialtyName;
    private Integer yearsExperience;
    private String biography;
    private String officeAddress;
    private ConsultationMode consultationMode;
    private UUID profilePictureId;

    public DoctorPublicResponse() {
    }

    public DoctorPublicResponse(UUID id, UUID userId, String firstname, String lastname,
                                String specialtyName, Integer yearsExperience, String biography,
                                String officeAddress, ConsultationMode consultationMode,
                                UUID profilePictureId) {
        this.id = id;
        this.userId = userId;
        this.firstname = firstname;
        this.lastname = lastname;
        this.specialtyName = specialtyName;
        this.yearsExperience = yearsExperience;
        this.biography = biography;
        this.officeAddress = officeAddress;
        this.consultationMode = consultationMode;
        this.profilePictureId = profilePictureId;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getSpecialtyName() {
        return specialtyName;
    }

    public void setSpecialtyName(String specialtyName) {
        this.specialtyName = specialtyName;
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

    public UUID getProfilePictureId() {
        return profilePictureId;
    }

    public void setProfilePictureId(UUID profilePictureId) {
        this.profilePictureId = profilePictureId;
    }
}
