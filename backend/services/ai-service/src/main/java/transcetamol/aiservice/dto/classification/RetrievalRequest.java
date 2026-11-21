package transcetamol.aiservice.dto.classification;



public record RetrievalRequest(
        MedicalCategory category,
        RetrievalScope scope
) {
}