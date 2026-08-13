package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.ConsultationMode;
import com.transcetamol.userservice.models.enums.Gender;
import com.transcetamol.userservice.models.enums.PreferredLanguage;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class CompleteDoctorProfileRequest {

    // users table
    @Size(max = 30, message = "Phone number must not exceed 30 characters")
    private String phoneNumber;
    private Gender gender;
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String addressLine;
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;
    @Size(max = 30, message = "Postal code must not exceed 30 characters")
    private String postalCode;
    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;
    private PreferredLanguage preferredLanguage;
    @Size(max = 50, message = "Timezone must not exceed 50 characters")
    private String timezone;
    private UUID profilePictureId;

    // doctor_profiles table
    private UUID specialtyId;
    @NotBlank(message = "License number is required")
    @Size(max = 100, message = "License number must not exceed 100 characters")
    private String licenseNumber;
    @Min(value = 0, message = "Years of experience must be positive")
    private Integer yearsExperience;
    @Size(max = 2000, message = "Biography must not exceed 2000 characters")
    private String biography;
    @Size(max = 255, message = "Office address must not exceed 255 characters")
    private String officeAddress;
    @NotNull(message = "Consultation mode is required")
    private ConsultationMode consultationMode;
}
