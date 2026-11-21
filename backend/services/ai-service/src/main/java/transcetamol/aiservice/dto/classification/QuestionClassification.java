package transcetamol.aiservice.dto.classification;

import java.util.List;

// 1st AI RESPONSE
// return of the model after classification
public record QuestionClassification(
        QuestionRoute route,
        List<RetrievalRequest> retrievals,
        String clarificationQuestion
) {
}

