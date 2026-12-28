package com.transcetamol.doctorverificationservice.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class VerificationApplicationDetailResponse {

    private VerificationApplicationSummaryResponse summary;
    private String specialistFrom; // reserved
    private ProfessionalSnapshot professionalSnapshot;
    private String applicantNote;
    private String reviewerName;
    private List<VerificationDocumentResponse> documents;
    private ReviewSnapshot finalReview;
    private List<String> allowedActions;
    private String declarationVersion;

    @Getter
    @Builder
    public static class ProfessionalSnapshot {
        private String licenceNumber;
        private String licenseIssuingAuthority;
        private String licenseIssuingCountry;
        private java.time.LocalDate licenseIssuedOn;
        private java.time.LocalDate licenseExpiresOn;
    }

    @Getter
    @Builder
    public static class ReviewSnapshot {
        private String decision;
        private String reason;
        private UUID reviewedByUserId;
        private String reviewerName;
        private Instant reviewedAt;
    }
}
