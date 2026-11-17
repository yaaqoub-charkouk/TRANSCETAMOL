package transcetamol.aiservice.dto.external.medical_service.allergy;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.enums.external.medical_service.SeverityLevel;

import java.util.UUID;




@Getter
@AllArgsConstructor
public class AllergyOverviewResponse {

    private UUID id;

    private String allergen;

    private SeverityLevel severity;

}
