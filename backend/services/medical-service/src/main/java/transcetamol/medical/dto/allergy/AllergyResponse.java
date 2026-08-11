package transcetamol.medical.dto.allergy;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.enums.AllergyClinicalStatus;
import transcetamol.medical.enums.AllergyType;
import transcetamol.medical.enums.AllergyVerificationStatus;
import transcetamol.medical.enums.SeverityLevel;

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