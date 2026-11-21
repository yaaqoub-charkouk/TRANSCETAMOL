package transcetamol.aiservice.dto.context;

import transcetamol.aiservice.dto.external.medical_service.prescription.PrescriptionResponse;
import transcetamol.aiservice.dto.external.medical_service.prescription.PrescriptionDetailsResponse;

public record PrescriptionContext(
        PrescriptionResponse summary,
        PrescriptionDetailsResponse details
) {
}
