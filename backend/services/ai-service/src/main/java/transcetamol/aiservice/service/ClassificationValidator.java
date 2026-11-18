package transcetamol.aiservice.service;

import org.springframework.stereotype.Component;
import transcetamol.aiservice.dto.classification.QuestionClassification;

@Component
public class ClassificationValidator {

    public void validate(QuestionClassification result)
    {
        // 1 - check if the ai classification response is missing a field
        if (result == null
                || result.route() == null
                || result.retrievals() == null) {
            throw new IllegalArgumentException(
                    "Classification must include route and retrievals."
            );
        }

        // 2 - check if any retrieval
        for (var retrieval : result.retrievals()) {
            if (retrieval == null
                    || retrieval.category() == null
                    || retrieval.scope() == null) {
                throw new IllegalArgumentException(
                        "Each retrieval must include category and scope."
                );
            }
        }

        boolean hasRetrievals = !result.retrievals().isEmpty();

        boolean hasClarification =
                result.clarificationQuestion() != null
                        && !result.clarificationQuestion().isBlank();

        switch (result.route()) {
            case GENERAL -> {
                if (hasRetrievals || hasClarification) {
                    throw new IllegalArgumentException(
                            "GENERAL must not request records or clarification."
                    );
                }
            }

            case MEDICAL_RECORDS -> {
                if (!hasRetrievals || hasClarification) {
                    throw new IllegalArgumentException(
                            "MEDICAL_RECORDS requires retrievals and no clarification."
                    );
                }
            }

            case CLARIFICATION -> {
                if (hasRetrievals || !hasClarification) {
                    throw new IllegalArgumentException(
                            "CLARIFICATION requires a question and no retrievals."
                    );
                }
            }
        }
    }
}