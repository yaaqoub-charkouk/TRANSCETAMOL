package transcetamol.aiservice.dto.context;

import transcetamol.aiservice.dto.external.medical_service.medicalFolder.PatientMedicalFolderResponse;
import transcetamol.aiservice.dto.external.medical_service.medicalFolder.MedicalFolderOverviewResponse;

public record MedicalOverviewContext(
        PatientMedicalFolderResponse folder,
        MedicalFolderOverviewResponse overview,
        String coverage
) {
}
