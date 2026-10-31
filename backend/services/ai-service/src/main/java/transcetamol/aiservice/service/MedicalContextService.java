package transcetamol.aiservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import transcetamol.aiservice.clients.MedicalServiceClient;
import transcetamol.aiservice.dto.classification.RetrievalRequest;
import transcetamol.aiservice.dto.classification.RetrievalScope;
import transcetamol.aiservice.dto.context.MedicalContextSection;
import transcetamol.aiservice.dto.external.medical_service.allergy.AllergyResponse;
import transcetamol.aiservice.enums.external.medical_service.AllergyClinicalStatus;

import java.util.List;
import java.util.UUID;



@Service
@RequiredArgsConstructor
public class MedicalContextService {

    private final MedicalServiceClient medicalServiceClient;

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


    public MedicalContextSection getMyContext(
            String authorization,
            RetrievalRequest retrieval
    ) {
        List<?> records = switch (retrieval.category()) {
            case ALLERGIES ->
                    getMyAllergies(authorization, retrieval.scope());

            default -> throw new UnsupportedOperationException(
                    "Retrieval is not implemented for: " + retrieval.category()
            );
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

            default -> throw new UnsupportedOperationException(
                    "Retrieval is not implemented for: " + retrieval.category()
            );
        };

        return new MedicalContextSection(
                retrieval.category(),
                retrieval.scope(),
                records
        );
    }
}