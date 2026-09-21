package transcetamol.medical.dto.consultation;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import transcetamol.medical.enums.PrescriptionItemType;

import java.math.BigDecimal;


@Getter
@Setter
@NoArgsConstructor
public class UpdatePrescriptionItemRequest {

    private PrescriptionItemType type;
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