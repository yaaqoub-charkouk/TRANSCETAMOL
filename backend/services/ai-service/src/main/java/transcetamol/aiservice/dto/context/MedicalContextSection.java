package transcetamol.aiservice.dto.context;

import transcetamol.aiservice.dto.classification.MedicalCategory;
import transcetamol.aiservice.dto.classification.RetrievalScope;

import java.util.List;


// the retreived data gived to the AI model
public record MedicalContextSection(
        MedicalCategory category,
        RetrievalScope scope,
        List<?> records
) {
}