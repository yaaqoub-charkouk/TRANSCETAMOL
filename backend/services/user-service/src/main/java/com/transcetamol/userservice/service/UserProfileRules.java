package com.transcetamol.userservice.service;

import com.transcetamol.userservice.models.User;
import com.transcetamol.userservice.models.enums.Gender;
import com.transcetamol.userservice.models.enums.PreferredLanguage;
import com.transcetamol.userservice.models.enums.RegistrationStatus;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import com.transcetamol.userservice.exception.PhoneVerificationException;
import java.util.Objects;

import java.time.LocalDate;
import java.util.UUID;

/** shared profile fields and registration rules */
@Component
public class UserProfileRules {

    @Value("${phone-verification.enabled:false}")
    private boolean phoneVerificationEnabled;

    void updateRegistrationStatus(User user) {
        if (user.getRegistrationStatus() == RegistrationStatus.SUSPENDED) {
            return;
        }
        if (user.isProfileCompleted() && user.isEmailVerified() && (!phoneVerificationEnabled || user.isPhoneVerified())) {
            user.setRegistrationStatus(RegistrationStatus.ACTIVE);
        } else {
            user.setRegistrationStatus(RegistrationStatus.PENDING);
        }
    }

    void fillUserProfileData(User user, String phoneNumber, Gender gender, LocalDate dateOfBirth,
                             String addressLine, String city, String postalCode, String country,
                             PreferredLanguage preferredLanguage, String timezone, UUID profilePictureId) {
        String phone = phoneNumber == null ? user.getPhoneNumber() : PhoneNumbers.normalize(phoneNumber);
        if (phoneVerificationEnabled && (!user.isPhoneVerified() || phone == null || !phone.equals(user.getPhoneNumber()))) {
            throw new PhoneVerificationException(
                    HttpStatus.CONFLICT, "PHONE_NOT_VERIFIED", "Verify this phone number before completing your profile.");
        }
        if (!Objects.equals(phone, user.getPhoneNumber())) {
            user.setPhoneNumber(phone);
            user.setPhoneVerified(false);
        }
        if (gender != null) {
            user.setGender(gender);
        }
        if (dateOfBirth != null) {
            user.setDateOfBirth(dateOfBirth);
        }
        if (addressLine != null) {
            user.setAddressLine(addressLine);
        }
        if (city != null) {
            user.setCity(city);
        }
        if (postalCode != null) {
            user.setPostalCode(postalCode);
        }
        if (country != null) {
            user.setCountry(country);
        }
        if (preferredLanguage != null) {
            user.setPreferredLanguage(preferredLanguage);
        }
        if (timezone != null) {
            user.setTimezone(timezone);
        }
        if (profilePictureId != null) {
            user.setProfilePictureId(profilePictureId);
        }
    }

    void markProfileCompleted(User user) {
        user.setProfileCompleted(true);
        updateRegistrationStatus(user);
    }
}
