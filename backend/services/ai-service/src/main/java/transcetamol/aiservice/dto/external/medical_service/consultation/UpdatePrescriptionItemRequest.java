package transcetamol.aiservice.dto.external.medical_service.consultation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import transcetamol.aiservice.enums.external.medical_service.PrescriptionItemType;

import java.math.BigDecimal;


@Getter
@Setter
@NoArgsConstructor
public class UpdatePrescriptionItemRequest {

    private PrescriptionItemType type;
    @Pattern(
            regexp = "(?s).*\\S.*",
            message = "Label must not be blank"
    )
    private String label;
    private String details;
    private String dosage;
    private String dosageUnit;
    private String frequency;
    private String duration;
    private String route;
    private BigDecimal quantity;
    private String instructions;
    private Integer priority;
}