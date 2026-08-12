package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.BloodType;
import com.transcetamol.userservice.models.enums.Gender;
import com.transcetamol.userservice.models.enums.PreferredLanguage;

import java.time.LocalDate;
import java.util.UUID;

public class CompletePatientProfileRequest {

    // users table
    private String phoneNumber;
    private Gender gender;
    private LocalDate dateOfBirth;
    private String addressLine;
    private String city;
    private String postalCode;
    private String country;
    private PreferredLanguage preferredLanguage;
    private String timezone;
    private UUID profilePictureId;

    // patient_profiles table
    private BloodType bloodType;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyContactRelationship;

    public CompletePatientProfileRequest() {
    }

    public CompletePatientProfileRequest(String phoneNumber, Gender gender, LocalDate dateOfBirth,
                                         String addressLine, String city, String postalCode, String country,
                                         PreferredLanguage preferredLanguage, String timezone, UUID profilePictureId,
                                         BloodType bloodType, String emergencyContactName,
                                         String emergencyContactPhone, String emergencyContactRelationship) {
        this.phoneNumber = phoneNumber;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.addressLine = addressLine;
        this.city = city;
        this.postalCode = postalCode;
        this.country = country;
        this.preferredLanguage = preferredLanguage;
        this.timezone = timezone;
        this.profilePictureId = profilePictureId;
        this.bloodType = bloodType;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactPhone = emergencyContactPhone;
        this.emergencyContactRelationship = emergencyContactRelationship;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public void setAddressLine(String addressLine) {
        this.addressLine = addressLine;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public PreferredLanguage getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(PreferredLanguage preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public UUID getProfilePictureId() {
        return profilePictureId;
    }

    public void setProfilePictureId(UUID profilePictureId) {
        this.profilePictureId = profilePictureId;
    }

    public BloodType getBloodType() {
        return bloodType;
    }

    public void setBloodType(BloodType bloodType) {
        this.bloodType = bloodType;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
    }

    public String getEmergencyContactPhone() {
        return emergencyContactPhone;
    }

    public void setEmergencyContactPhone(String emergencyContactPhone) {
        this.emergencyContactPhone = emergencyContactPhone;
    }

    public String getEmergencyContactRelationship() {
        return emergencyContactRelationship;
    }

    public void setEmergencyContactRelationship(String emergencyContactRelationship) {
        this.emergencyContactRelationship = emergencyContactRelationship;
    }
}
