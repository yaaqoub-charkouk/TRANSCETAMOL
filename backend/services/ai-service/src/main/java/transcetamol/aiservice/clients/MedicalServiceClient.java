package transcetamol.aiservice.clients;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import transcetamol.aiservice.dto.external.medical_service.allergy.AllergyResponse;

import java.util.List;
import java.util.UUID;



@HttpExchange("/api/medical/context")
public interface MedicalServiceClient {

    // patient /me
    @GetExchange("/me/allergies")
    List<AllergyResponse> getMyAllergies(
            @RequestHeader("Authorization") String authorization
    );

    // doctor-patient
    @GetExchange("/patients/{patientId}/allergies")
    List<AllergyResponse> getPatientAllergies(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("patientId") UUID patientId
    );
}