package transcetamol.medical.dto.medicalFolder;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.dto.allergy.AllergyOverviewResponse;
import transcetamol.medical.dto.consultation.ConsultationResponse;
import transcetamol.medical.dto.treatment.TreatmentOverviewResponse;
import transcetamol.medical.dto.vaccination.VaccinationOverviewResponse;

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
