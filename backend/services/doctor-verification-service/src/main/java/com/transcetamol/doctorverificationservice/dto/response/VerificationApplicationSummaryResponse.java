package com.transcetamol.doctorverificationservice.dto.response;

import com.transcetamol.doctorverificationservice.models.enums.ProfessionalCategory;
import com.transcetamol.doctorverificationservice.models.enums.VerificationApplicationStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class VerificationApplicationSummaryResponse {

    private UUID applicationId;
    private UUID caseId;
    private Integer revision;
    private VerificationApplicationStatus status;
    private UUID doctorUserId;
    private String doctorFirstName;
    private String doctorLastName;
    private ProfessionalCategory professionalCategory;
    private String specialtyName;
    private UUID assignedReviewerUserId;
    private Instant submittedAt;
    private Instant decidedAt;
}