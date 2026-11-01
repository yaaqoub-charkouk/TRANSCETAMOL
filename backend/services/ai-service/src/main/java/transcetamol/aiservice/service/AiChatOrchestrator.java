package transcetamol.aiservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import transcetamol.aiservice.dto.classification.QuestionClassification;
import transcetamol.aiservice.dto.classification.RetrievalRequest;
import transcetamol.aiservice.dto.context.MedicalContextSection;
import transcetamol.aiservice.enums.external.medical_service.external.user_service.Role;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;


// router on classification
@Service
@RequiredArgsConstructor
public class AiChatOrchestrator {

    private final ClassificationService classificationService;
    private final MedicalContextService medicalContextService;
    private final AiChatService         aiChatService;
    private final ObjectMapper          objectMapper;



    public String chatForPatient(
            String message,
            String authorization
    ) {
        return processChat(
                message,
                Role.PATIENT,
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
                Role.DOCTOR,
                retrieval -> medicalContextService.getPatientContext(
                        authorization,
                        patientId,
                        retrieval
                )
        );
    }

    private String processChat(
            String message,
            Role role,
            Function<RetrievalRequest, MedicalContextSection> retrieveContext
    )
    {
        // 1 - classify the request & decide what to retreive
        QuestionClassification classification = classificationService.classify(message); // todo: add role so that the ai can classify better

        // route to the correct ai service method
        return switch (classification.route()) {
            case GENERAL -> aiChatService.chat(message, role);

            case CLARIFICATION -> classification.clarificationQuestion();

            case MEDICAL_RECORDS -> {
                List<MedicalContextSection> context =
                        classification.retrievals().stream()
                                .map(retrieveContext)
                                .toList();

                String contextJson =
                        objectMapper.writeValueAsString(context);

                yield aiChatService.chatWithContext(message, contextJson, role);
            }
        };
    }



}