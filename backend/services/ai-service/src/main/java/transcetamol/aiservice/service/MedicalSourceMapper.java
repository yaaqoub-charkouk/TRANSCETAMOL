package transcetamol.aiservice.service;

import org.springframework.stereotype.Component;
import transcetamol.aiservice.dto.context.MedicalContextSection;
import transcetamol.aiservice.dto.source.MedicalSource;
import transcetamol.aiservice.dto.classification.MedicalCategory;
import transcetamol.aiservice.dto.external.medical_service.allergy.AllergyResponse;
import transcetamol.aiservice.dto.context.MedicalOverviewContext;
import transcetamol.aiservice.dto.context.PrescriptionContext;
import transcetamol.aiservice.dto.external.medical_service.consultation.ConsultationDetailsResponse;
import transcetamol.aiservice.dto.external.medical_service.treatment.TreatmentResponse;
import transcetamol.aiservice.dto.external.medical_service.vaccination.VaccinationResponse;
import transcetamol.aiservice.dto.external.medical_service.medicalReport.MedicalReportResponse;
import java.util.List;


@Component
public class MedicalSourceMapper {

    public MedicalSource fromAllergy(AllergyResponse allergy) {

        return new MedicalSource(
                MedicalCategory.ALLERGIES,
                allergy.getId(),
                allergy.getAllergen() + " allergy"
        );
    }

    public MedicalSource fromConsultation(ConsultationDetailsResponse consultation) {
        String label = consultation.getStartedAt() == null
                ? "Consultation"
                : "Consultation — " + consultation.getStartedAt().toLocalDate();

        return new MedicalSource(
                MedicalCategory.CONSULTATIONS,
                consultation.getId(),
                label
        );
    }

    public MedicalSource fromPrescription(PrescriptionContext prescription) {
        var summary = prescription.summary();

        String label = summary.getCreatedAt() == null
                ? "Prescription"
                : "Prescription — " + summary.getCreatedAt().toLocalDate();

        return new MedicalSource(
                MedicalCategory.PRESCRIPTIONS,
                summary.getId(),
                label
        );
    }

    public MedicalSource fromTreatment(TreatmentResponse treatment) {
        return new MedicalSource(
                MedicalCategory.TREATMENTS,
                treatment.getId(),
                treatment.getTitle()
        );
    }

    public MedicalSource fromVaccination(VaccinationResponse vaccination) {
        return new MedicalSource(
                MedicalCategory.VACCINATIONS,
                vaccination.getId(),
                vaccination.getVaccineName()
        );
    }

    public MedicalSource fromReport(MedicalReportResponse report) {
        return new MedicalSource(
                MedicalCategory.REPORTS,
                report.getId(),
                report.getTitle() + " — metadata only"
        );
    }

    public MedicalSource fromOverview(MedicalOverviewContext overview) {
        return new MedicalSource(
                MedicalCategory.OVERVIEW,
                overview.folder().getId(),
                "Medical folder overview"
        );
    }




    public List<MedicalSource> fromSection(MedicalContextSection section) {
        return section.records().stream()
                .map(record -> switch (section.category()) {
                    case ALLERGIES ->
                            fromAllergy((AllergyResponse) record);

                    case CONSULTATIONS ->
                            fromConsultation((ConsultationDetailsResponse) record);

                    case PRESCRIPTIONS ->
                            fromPrescription((PrescriptionContext) record);

                    case TREATMENTS ->
                            fromTreatment((TreatmentResponse) record);

                    case VACCINATIONS ->
                            fromVaccination((VaccinationResponse) record);

                    case REPORTS ->
                            fromReport((MedicalReportResponse) record);

                    case OVERVIEW ->
                            fromOverview((MedicalOverviewContext) record);
                })
                .toList();
    }

}