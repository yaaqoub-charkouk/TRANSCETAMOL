package transcetamol.aiservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import transcetamol.aiservice.dto.classification.QuestionClassification;
import transcetamol.aiservice.dto.classification.RetrievalRequest;
import transcetamol.aiservice.dto.context.MedicalContextSection;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;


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
        return processChat(
                message,
                retrieval -> medicalContextService.getMyContext(
                        authorization,
                        retrieval
                )
        );
    }

    public String chatForDoctor(
            String message,
            String authorization,
            UUID patientId
    ) {
        return processChat(
                message,
                retrieval -> medicalContextService.getPatientContext(
                        authorization,
                        patientId,
                        retrieval
                ) // the function will be used to retreive data
        );
    }

    private String processChat(
            String message,
            Function<RetrievalRequest, MedicalContextSection> retrieveContext
    )
    {
        QuestionClassification classification = classificationService.classify(message);

        return switch (classification.route()) {
            case GENERAL -> aiChatService.chat(message);

            case CLARIFICATION -> classification.clarificationQuestion();

            case MEDICAL_RECORDS -> {
                List<MedicalContextSection> context =
                        classification.retrievals().stream()
                                .map(retrieveContext)
                                .toList();

                String contextJson =
                        objectMapper.writeValueAsString(context);

                yield aiChatService.chatWithContext(message, contextJson);
            }
        };
    }



}