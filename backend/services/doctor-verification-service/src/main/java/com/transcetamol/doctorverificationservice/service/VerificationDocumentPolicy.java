package com.transcetamol.doctorverificationservice.service;

import com.transcetamol.doctorverificationservice.models.VerificationDocument;
import com.transcetamol.doctorverificationservice.models.enums.DocumentReviewStatus;
import com.transcetamol.doctorverificationservice.models.enums.ProfessionalCategory;
import com.transcetamol.doctorverificationservice.models.enums.VerificationDocumentType;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class VerificationDocumentPolicy {

    public Set<VerificationDocumentType> mandatoryTypes(ProfessionalCategory category) {
        Set<VerificationDocumentType> mandatory = EnumSet.of(
            VerificationDocumentType.IDENTITY_DOCUMENT,
            VerificationDocumentType.MEDICAL_DEGREE,
            VerificationDocumentType.MEDICAL_LICENSE
        );
        if (category == ProfessionalCategory.SPECIALIST) {
            mandatory.add(VerificationDocumentType.SPECIALTY_CERTIFICATE);
        }
        return mandatory;
    }

    public Set<VerificationDocumentType> missingTypes(List<VerificationDocument> documents,
                                                      ProfessionalCategory category) {
        Set<VerificationDocumentType> present = documents.stream()
                .map(VerificationDocument::getDocumentType)
                .collect(Collectors.toSet());
        Set<VerificationDocumentType> missing = EnumSet.copyOf(mandatoryTypes(category));
        missing.removeAll(present);
        return missing;
    }

    public boolean allMandatoryAccepted(List<VerificationDocument> documents, ProfessionalCategory category) {
        Set<VerificationDocumentType> acceptedTypes = documents.stream()
                .filter(d -> d.getReviewStatus() == DocumentReviewStatus.ACCEPTED)
                .map(VerificationDocument::getDocumentType)
                .collect(Collectors.toSet());
        return acceptedTypes.containsAll(mandatoryTypes(category));
    }
}