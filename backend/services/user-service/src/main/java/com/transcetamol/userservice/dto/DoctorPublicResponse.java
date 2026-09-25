package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.ConsultationMode;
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
public class DoctorPublicResponse {

    private UUID id;
    private UUID userId;
    private String firstName;
    private String lastName;
    private String specialtyName;
    private Integer yearsExperience;
    private String biography;
    private String officeAddress;
    private ConsultationMode consultationMode;
    private UUID profilePictureId;
}
