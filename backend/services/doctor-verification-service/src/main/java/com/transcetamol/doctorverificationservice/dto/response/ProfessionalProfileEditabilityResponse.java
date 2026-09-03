package com.transcetamol.doctorverificationservice.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class ProfessionalProfileEditabilityResponse {

    private UUID doctorUserId;
    private boolean editable;
    private String reasonCode;
}