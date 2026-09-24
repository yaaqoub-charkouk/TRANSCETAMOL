package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.Gender;
import com.transcetamol.userservice.models.enums.PreferredLanguage;
import com.transcetamol.userservice.models.enums.RegistrationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UserResponse {

    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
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
    private RegistrationStatus registrationStatus;
    private boolean emailVerified;
    private boolean phoneVerified;
    private boolean profileCompleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
