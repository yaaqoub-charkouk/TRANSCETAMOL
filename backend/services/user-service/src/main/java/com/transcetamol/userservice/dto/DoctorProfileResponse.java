package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.ConsultationMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class DoctorProfileResponse {

    private UUID id;
    private UUID userId;
    private UUID specialtyId;
    private String specialtyName;
    private String licenseNumber;
    private Integer yearsExperience;
    private String biography;
    private String officeAddress;
    private ConsultationMode consultationMode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
