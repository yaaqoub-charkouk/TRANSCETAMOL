package transcetamol.aiservice.dto.external.medical_service.prescription;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.enums.external.medical_service.PrescriptionItemType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class PrescriptionItemResponse {

    private UUID id;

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

    private LocalDateTime createdAt;
}