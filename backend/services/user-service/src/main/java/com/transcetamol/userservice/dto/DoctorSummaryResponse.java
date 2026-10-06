package com.transcetamol.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class DoctorSummaryResponse {
    private UUID id;
    private String firstName;
    private String lastName;
    private String specialty;
    private UUID profilePictureId;
}
