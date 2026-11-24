package transcetamol.aiservice.dto.source;

import transcetamol.aiservice.dto.classification.MedicalCategory;
import java.util.UUID;



public record MedicalSource(
        MedicalCategory category,
        UUID id,
        String label
) {}