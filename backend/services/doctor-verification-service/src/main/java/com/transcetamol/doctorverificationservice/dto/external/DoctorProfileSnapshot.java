package com.transcetamol.doctorverificationservice.dto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorProfileSnapshot {

    private UUID id;
    private UUID userId;
    private UUID specialtyId;
    private String specialtyName;
    private String licenseNumber;
    private Integer yearsExperience;
    private String biography;
    private String officeAddress;
}