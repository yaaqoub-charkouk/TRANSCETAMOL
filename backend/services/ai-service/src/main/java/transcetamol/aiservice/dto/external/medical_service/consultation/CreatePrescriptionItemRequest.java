package transcetamol.aiservice.dto.external.medical_service.consultation;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import transcetamol.aiservice.enums.external.medical_service.PrescriptionItemType;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class CreatePrescriptionItemRequest {

    @NotNull
    private PrescriptionItemType type;

    @NotBlank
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