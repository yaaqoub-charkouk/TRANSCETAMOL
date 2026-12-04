package com.transcetamol.doctorverificationservice.service;

import com.transcetamol.doctorverificationservice.dto.response.VerificationDocumentResponse;
import com.transcetamol.doctorverificationservice.models.VerificationDocument;

/** Converts a stored verification document to its API response. */
public final class VerificationDocumentMapper {
    private VerificationDocumentMapper() {}

    public static VerificationDocumentResponse toResponse(VerificationDocument document) {
        return VerificationDocumentResponse.builder()
                .documentId(document.getId())
                .fileId(document.getFileId())
                .documentType(document.getDocumentType())
                .documentNumber(document.getDocumentNumber())
                .issuingAuthority(document.getIssuingAuthority())
                .issuingCountry(document.getIssuingCountry())
                .issuedOn(document.getIssuedOn())
                .expiresOn(document.getExpiresOn())
                .fileName(document.getFileName())
                .mimeType(document.getMimeType())
                .size(document.getFileSize())
                .checksum(document.getChecksum())
                .reviewStatus(document.getReviewStatus())
                .reviewComment(document.getReviewComment())
                .reviewedByUserId(document.getReviewedByUserId())
                .reviewedAt(document.getReviewedAt())
                .build();
    }
}
