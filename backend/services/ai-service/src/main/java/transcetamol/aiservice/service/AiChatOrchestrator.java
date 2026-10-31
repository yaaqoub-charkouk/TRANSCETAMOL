package transcetamol.aiservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import transcetamol.aiservice.dto.context.MedicalContextSection;

import java.util.List;


// router on classification
@Service
@RequiredArgsConstructor
public class AiChatOrchestrator {

    private final ClassificationService classificationService;
    private final MedicalContextService medicalContextService;
    private final AiChatService aiChatService;
    private final ObjectMapper objectMapper;

    public String chatForPatient(
            String message,
            String authorization
    ) {
        // 1 - ask the model to classify the request : what data should i retreive ?
        var classification = classificationService.classify(message);

        // 2 - route , and return the correct response
        return switch (classification.route()) {
            case GENERAL -> aiChatService.chat(message);

            case CLARIFICATION -> classification.clarificationQuestion();

            // route to the correct client method
            case MEDICAL_RECORDS -> {
                List<MedicalContextSection> context =
                        classification.retrievals().stream()
                                .map(retrieval ->
                                        medicalContextService.getMyContext(
                                                authorization,
                                                retrieval
                                        )
                                )
                                .toList();

                String contextJson =
                        objectMapper.writeValueAsString(context);

                yield aiChatService.chatWithContext(
                        message,
                        contextJson
                );
            }
        };
    }
}