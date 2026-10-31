package transcetamol.aiservice.dto.external.medical_service.allergy;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.enums.external.medical_service.AllergyClinicalStatus;
import transcetamol.aiservice.enums.external.medical_service.AllergyType;
import transcetamol.aiservice.enums.external.medical_service.AllergyVerificationStatus;
import transcetamol.aiservice.enums.external.medical_service.SeverityLevel;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class AllergyResponse {

    private UUID id;

    private String allergen;

    private AllergyType allergyType;

    private String reaction;

    private SeverityLevel severity;

    private AllergyClinicalStatus clinicalStatus;

    private AllergyVerificationStatus verificationStatus;

    private LocalDateTime discoveredAt;

    private String notes;
}