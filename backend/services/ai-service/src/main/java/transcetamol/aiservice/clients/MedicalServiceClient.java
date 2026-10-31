package transcetamol.aiservice.clients;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import transcetamol.aiservice.dto.external.medical_service.allergy.AllergyResponse;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestParam;
import transcetamol.aiservice.enums.external.medical_service.AllergyClinicalStatus;


@HttpExchange("/api/medical/context")
public interface MedicalServiceClient {

    @GetExchange("/me/allergies")
    List<AllergyResponse> getMyAllergies(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(name = "status", required = false)
            AllergyClinicalStatus status,
            @RequestParam(name = "limit", required = false)
            Integer limit
    );

    @GetExchange("/patients/{patientId}/allergies")
    List<AllergyResponse> getPatientAllergies(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "status", required = false)
            AllergyClinicalStatus status,
            @RequestParam(name = "limit", required = false)
            Integer limit
    );
}