package transcetamol.medical.dto.allergy;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.enums.SeverityLevel;

import java.util.UUID;




@Getter
@AllArgsConstructor
public class AllergyOverviewResponse {

    private UUID id;

    private String allergen;

    private SeverityLevel severity;

}
