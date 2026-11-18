package transcetamol.medical.dto.consultation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import transcetamol.medical.enums.AllergyClinicalStatus;
import transcetamol.medical.enums.AllergyType;
import transcetamol.medical.enums.AllergyVerificationStatus;
import transcetamol.medical.enums.SeverityLevel;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class CreateAllergyRequest {

    @NotBlank
    private String allergen;

    @NotNull
    private AllergyType allergyType;

    @NotBlank
    private String reaction;

    @NotNull
    private SeverityLevel severity;

    @NotNull
    private AllergyClinicalStatus clinicalStatus;

    @NotNull
    private AllergyVerificationStatus verificationStatus;

    private LocalDateTime discoveredAt;

    private String notes;
}