package com.transcetamol.doctorverificationservice.dto.response;

import com.transcetamol.doctorverificationservice.models.enums.DoctorVerificationStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class DoctorAccessStatusResponse {

    private UUID doctorUserId;
    private DoctorVerificationStatus verificationStatus;
    private boolean doctorAccessAllowed;
    private Instant checkedAt;
}