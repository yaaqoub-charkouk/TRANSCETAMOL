package transcetamol.aiservice.dto.external.medical_service.medicalFolder;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.dto.external.medical_service.allergy.AllergyOverviewResponse;
import transcetamol.aiservice.dto.external.medical_service.consultation.ConsultationResponse;
import transcetamol.aiservice.dto.external.medical_service.treatment.TreatmentOverviewResponse;
import transcetamol.aiservice.dto.external.medical_service.vaccination.VaccinationOverviewResponse;

import java.util.List;


@Getter
@AllArgsConstructor
public class MedicalFolderOverviewResponse {

    private long activeTreatmentsCount;
    
    private long activeAllergiesCount;

    private List<TreatmentOverviewResponse> activeTreatments;

    private List<AllergyOverviewResponse> activeAllergies;

    private VaccinationOverviewResponse nextVaccination;

    private ConsultationResponse latestConsultation;
}
