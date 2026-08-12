package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.Gender;
import com.transcetamol.userservice.models.enums.PreferredLanguage;

import java.time.LocalDate;
import java.util.UUID;

public class CompleteResponsibleProfileRequest {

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

    public CompleteResponsibleProfileRequest() {
    }

    public CompleteResponsibleProfileRequest(String phoneNumber, Gender gender, LocalDate dateOfBirth,
                                             String addressLine, String city, String postalCode, String country,
                                             PreferredLanguage preferredLanguage, String timezone, UUID profilePictureId) {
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
}
