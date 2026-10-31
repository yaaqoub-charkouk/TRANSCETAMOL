package transcetamol.aiservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import transcetamol.aiservice.clients.MedicalServiceClient;
import transcetamol.aiservice.dto.external.medical_service.allergy.AllergyResponse;

import java.util.List;
import java.util.UUID;



@Service
@RequiredArgsConstructor
public class MedicalContextService {

    private final MedicalServiceClient medicalServiceClient;

    public List<AllergyResponse> getMyAllergies(String authorization) {
        return medicalServiceClient.getMyAllergies(authorization);
    }

    public List<AllergyResponse> getPatientAllergies(
            String authorization,
            UUID patientId
    ) {
        return medicalServiceClient.getPatientAllergies(
                authorization,
                patientId
        );
    }
}