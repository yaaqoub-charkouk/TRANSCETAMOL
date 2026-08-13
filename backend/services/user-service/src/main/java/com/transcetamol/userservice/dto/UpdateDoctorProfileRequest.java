package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.ConsultationMode;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpdateDoctorProfileRequest {

    private UUID specialtyId;
    @Min(value = 0, message = "Years of experience must be positive")
    private Integer yearsExperience;
    @Size(max = 2000, message = "Biography must not exceed 2000 characters")
    private String biography;
    @Size(max = 255, message = "Office address must not exceed 255 characters")
    private String officeAddress;
    private ConsultationMode consultationMode;
}
