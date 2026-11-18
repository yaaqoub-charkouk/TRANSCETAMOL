package transcetamol.aiservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import transcetamol.aiservice.clients.MedicalServiceClient;
import transcetamol.aiservice.dto.classification.RetrievalRequest;
import transcetamol.aiservice.dto.classification.RetrievalScope;
import transcetamol.aiservice.dto.context.MedicalContextSection;
import transcetamol.aiservice.dto.external.medical_service.allergy.AllergyResponse;
import transcetamol.aiservice.enums.external.medical_service.AllergyClinicalStatus;

import transcetamol.aiservice.dto.external.medical_service.prescription.PrescriptionResponse;
import transcetamol.aiservice.dto.external.medical_service.treatment.TreatmentResponse;
import transcetamol.aiservice.dto.external.medical_service.vaccination.VaccinationResponse;
import transcetamol.aiservice.dto.external.medical_service.medicalReport.MedicalReportResponse;
import transcetamol.aiservice.enums.external.medical_service.ConsultationStatus;
import transcetamol.aiservice.enums.external.medical_service.TreatmentStatus;
import transcetamol.aiservice.dto.external.medical_service.consultation.ConsultationDetailsResponse;

import transcetamol.aiservice.dto.context.PrescriptionContext;
import transcetamol.aiservice.dto.context.MedicalOverviewContext;
import java.util.List;
import java.util.UUID;



@Service
@RequiredArgsConstructor
public class MedicalContextService {

    private final MedicalServiceClient medicalServiceClient;


    public MedicalContextSection getMyContext(
            String authorization,
            RetrievalRequest retrieval
    ) {
        List<?> records = switch (retrieval.category()) {
            case ALLERGIES ->
                    getMyAllergies(authorization, retrieval.scope());

            case OVERVIEW -> getMyOverview(authorization, retrieval.scope());
            case CONSULTATIONS -> getMyConsultations(authorization, retrieval.scope());
            case PRESCRIPTIONS -> getMyPrescriptions(authorization, retrieval.scope());
            case TREATMENTS -> getMyTreatments(authorization, retrieval.scope());
            case VACCINATIONS -> getMyVaccinations(authorization, retrieval.scope());
            case REPORTS -> getMyReports(authorization, retrieval.scope());
        };

        return new MedicalContextSection(
                retrieval.category(),
                retrieval.scope(),
                records
        );
    }

    public MedicalContextSection getPatientContext(
            String authorization,
            UUID patientId,
            RetrievalRequest retrieval
    ) {
        List<?> records = switch (retrieval.category()) {
            case ALLERGIES ->
                    getPatientAllergies(
                            authorization,
                            patientId,
                            retrieval.scope()
                    );

            case OVERVIEW -> getPatientOverview(
                    authorization, patientId, retrieval.scope());

            case CONSULTATIONS -> getPatientConsultations(
                    authorization, patientId, retrieval.scope());

            case PRESCRIPTIONS -> getPatientPrescriptions(
                    authorization, patientId, retrieval.scope());

            case TREATMENTS -> getPatientTreatments(
                    authorization, patientId, retrieval.scope());

            case VACCINATIONS -> getPatientVaccinations(
                    authorization, patientId, retrieval.scope());

            case REPORTS -> getPatientReports(
                    authorization, patientId, retrieval.scope());

        };

        return new MedicalContextSection(
                retrieval.category(),
                retrieval.scope(),
                records
        );
    }



    // helpers to apply scope , specify retreival parameters
    public List<AllergyResponse> getMyAllergies(
            String authorization,
            RetrievalScope scope
    ) {
        return switch (scope) {
            case RELEVANT ->
                    medicalServiceClient.getMyAllergies(
                            authorization, null, null
                    );
            case ACTIVE ->
                    medicalServiceClient.getMyAllergies(
                            authorization, AllergyClinicalStatus.ACTIVE, null
                    );
            case LATEST ->
                    medicalServiceClient.getMyAllergies(
                            authorization, null, 1
                    );
        };
    }

    public List<AllergyResponse> getPatientAllergies(
            String authorization,
            UUID patientId,
            RetrievalScope scope
    ) {
        return switch (scope) {
            case RELEVANT ->
                    medicalServiceClient.getPatientAllergies(
                            authorization, patientId, null, null
                    );
            case ACTIVE ->
                    medicalServiceClient.getPatientAllergies(
                            authorization, patientId,
                            AllergyClinicalStatus.ACTIVE, null
                    );
            case LATEST ->
                    medicalServiceClient.getPatientAllergies(
                            authorization, patientId, null, 1
                    );
        };
    }



    public List<ConsultationDetailsResponse> getMyConsultations(
            String authorization,
            RetrievalScope scope)
    {
        var records = switch (scope)
        {
            case RELEVANT -> medicalServiceClient.getMyConsultations(
                    authorization, null, null);

            case LATEST -> medicalServiceClient.getMyConsultations(
                    authorization, null, 1);

            case ACTIVE -> medicalServiceClient.getMyConsultations(
                    authorization, ConsultationStatus.OPEN, null);

        };
        return records.stream()
                .map(record -> medicalServiceClient.getConsultationDetails(authorization, record.getId()))
                .toList();
    }

    public List<TreatmentResponse> getMyTreatments(String authorization,
                                                   RetrievalScope scope)
    {
        var records = switch (scope)
        {
            case RELEVANT -> medicalServiceClient.getMyTreatments(
                    authorization, null, null);

            case LATEST -> medicalServiceClient.getMyTreatments(
                    authorization, null, 1);

            case ACTIVE -> medicalServiceClient.getMyTreatments(
                    authorization, TreatmentStatus.ACTIVE, null);

        };
        return records;
    }

    public List<PrescriptionContext> getMyPrescriptions(String authorization, RetrievalScope scope) {
        var records = switch (scope) {
            case RELEVANT -> medicalServiceClient.getMyPrescriptions(authorization, null);
            case LATEST -> medicalServiceClient.getMyPrescriptions(authorization, 1);
            case ACTIVE -> throw new IllegalArgumentException("ACTIVE scope is not supported for PRESCRIPTIONS");
        };
        return records.stream()
                .map(record -> prescriptionContext(authorization, record))
                .toList();
    }

    public List<VaccinationResponse> getMyVaccinations(String authorization, RetrievalScope scope) {
        var records = switch (scope) {
            case RELEVANT -> medicalServiceClient.getMyVaccinations(authorization, null);
            case LATEST -> medicalServiceClient.getMyVaccinations(authorization, 1);
            case ACTIVE -> throw new IllegalArgumentException("ACTIVE scope is not supported for VACCINATIONS");
        };
        return records;
    }

    public List<MedicalReportResponse> getMyReports(String authorization, RetrievalScope scope) {
        var records = switch (scope) {
            case RELEVANT -> medicalServiceClient.getMyReports(authorization, null);
            case LATEST -> medicalServiceClient.getMyReports(authorization, 1);
            case ACTIVE -> throw new IllegalArgumentException("ACTIVE scope is not supported for REPORTS");
        };
        return records;
    }

    public List<MedicalOverviewContext> getMyOverview(String authorization, RetrievalScope scope) {
        if (scope != RetrievalScope.RELEVANT) {
            throw new IllegalArgumentException("OVERVIEW supports only RELEVANT scope");
        }
        return List.of(new MedicalOverviewContext(
                medicalServiceClient.getMyMedicalFolder(authorization),
                medicalServiceClient.getMyOverview(authorization),
                "Summary only: up to three active treatments and allergies, counts, next vaccination and latest consultation. Not the complete record history."
        ));
    }

    public List<ConsultationDetailsResponse> getPatientConsultations(String authorization, UUID patientId, RetrievalScope scope) {
        var records = switch (scope) {
            case RELEVANT -> medicalServiceClient.getPatientConsultations(authorization, patientId, null, null);
            case LATEST -> medicalServiceClient.getPatientConsultations(authorization, patientId, null, 1);
            case ACTIVE -> medicalServiceClient.getPatientConsultations(authorization, patientId, ConsultationStatus.OPEN, null);
        };
        return records.stream()
                .map(record -> medicalServiceClient.getConsultationDetails(authorization, record.getId()))
                .toList();
    }

    public List<TreatmentResponse> getPatientTreatments(String authorization, UUID patientId, RetrievalScope scope) {
        var records = switch (scope) {
            case RELEVANT -> medicalServiceClient.getPatientTreatments(authorization, patientId, null, null);
            case LATEST -> medicalServiceClient.getPatientTreatments(authorization, patientId, null, 1);
            case ACTIVE -> medicalServiceClient.getPatientTreatments(authorization, patientId, TreatmentStatus.ACTIVE, null);
        };
        return records;
    }

    public List<PrescriptionContext> getPatientPrescriptions(String authorization, UUID patientId, RetrievalScope scope) {
        var records = switch (scope) {
            case RELEVANT -> medicalServiceClient.getPatientPrescriptions(authorization, patientId, null);
            case LATEST -> medicalServiceClient.getPatientPrescriptions(authorization, patientId, 1);
            case ACTIVE -> throw new IllegalArgumentException("ACTIVE scope is not supported for PRESCRIPTIONS");
        };
        return records.stream()
                .map(record -> prescriptionContext(authorization, record))
                .toList();
    }

    public List<VaccinationResponse> getPatientVaccinations(String authorization, UUID patientId, RetrievalScope scope) {
        var records = switch (scope) {
            case RELEVANT -> medicalServiceClient.getPatientVaccinations(authorization, patientId, null);
            case LATEST -> medicalServiceClient.getPatientVaccinations(authorization, patientId, 1);
            case ACTIVE -> throw new IllegalArgumentException("ACTIVE scope is not supported for VACCINATIONS");
        };
        return records;
    }

    public List<MedicalReportResponse> getPatientReports(String authorization, UUID patientId, RetrievalScope scope) {
        var records = switch (scope) {
            case RELEVANT -> medicalServiceClient.getPatientReports(authorization, patientId, null);
            case LATEST -> medicalServiceClient.getPatientReports(authorization, patientId, 1);
            case ACTIVE -> throw new IllegalArgumentException("ACTIVE scope is not supported for REPORTS");
        };
        return records;
    }

    public List<MedicalOverviewContext> getPatientOverview(String authorization, UUID patientId, RetrievalScope scope) {
        if (scope != RetrievalScope.RELEVANT) {
            throw new IllegalArgumentException("OVERVIEW supports only RELEVANT scope");
        }
        return List.of(new MedicalOverviewContext(
                medicalServiceClient.getPatientMedicalFolder(authorization, patientId),
                medicalServiceClient.getPatientOverview(authorization, patientId),
                "Summary only: up to three active treatments and allergies, counts, next vaccination and latest consultation. Not the complete record history."
        ));
    }

    private PrescriptionContext prescriptionContext(String authorization, PrescriptionResponse summary) {
        var consultation = medicalServiceClient.getConsultationDetails(
                authorization, summary.getConsultationId()
        );
        var details = consultation.getPrescription();
        if (details == null || !summary.getId().equals(details.getId())) {
            throw new IllegalStateException("Prescription details do not match the retrieved prescription");
        }
        return new PrescriptionContext(summary, details);
    }
}