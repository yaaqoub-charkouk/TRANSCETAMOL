package com.transcetamol.doctorverificationservice.dto.response;

import com.transcetamol.doctorverificationservice.models.enums.DocumentReviewStatus;
import com.transcetamol.doctorverificationservice.models.enums.VerificationDocumentType;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
public class VerificationDocumentResponse {

    private UUID documentId;
    private UUID fileId;
    private VerificationDocumentType documentType;
    private String documentNumber;
    private String issuingAuthority;
    private String issuingCountry;
    private LocalDate issuedOn;
    private LocalDate expiresOn;
    private String fileName;
    private String mimeType;
    private Long size;
    private String checksum;
    private DocumentReviewStatus reviewStatus;
    private String reviewComment;
    private UUID reviewedByUserId;
    @lombok.Setter private String reviewerName;
    private Instant reviewedAt;
}
