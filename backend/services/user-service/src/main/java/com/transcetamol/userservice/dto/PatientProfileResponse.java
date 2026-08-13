package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.BloodType;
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
public class PatientProfileResponse {

    private UUID id;
    private UUID userId;
    private BloodType bloodType;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyContactRelationship;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
