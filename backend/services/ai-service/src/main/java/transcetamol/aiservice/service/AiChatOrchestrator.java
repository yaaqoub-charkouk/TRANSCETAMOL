package transcetamol.aiservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import transcetamol.aiservice.dto.external.communication_service.ChatHistoryMessage;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;
import tools.jackson.databind.ObjectMapper;

import transcetamol.aiservice.dto.classification.QuestionClassification;
import transcetamol.aiservice.dto.classification.RetrievalRequest;
import transcetamol.aiservice.dto.context.MedicalContextSection;
import transcetamol.aiservice.enums.external.user_service.Role;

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



    public Flux<String> chatForPatient(
            String message,
            List<ChatHistoryMessage> history,
            String authorization
    ) {
        return processChat(
                message,
                history,
                Role.PATIENT,
                retrieval -> medicalContextService.getMyContext(
                        authorization,
                        retrieval
                )
        );
    }

    public Flux<String> chatForDoctor(
            String message,
            List<ChatHistoryMessage> history,
            String authorization,
            UUID patientId
    ) {
        return processChat(
                message,
                history,
                Role.DOCTOR,
                retrieval -> medicalContextService.getPatientContext(
                        authorization,
                        patientId,
                        retrieval
                )
        );
    }

    private Flux<String> processChat(
            String message,
            List<ChatHistoryMessage> history,
            Role role,
            Function<RetrievalRequest, MedicalContextSection> retrieveContext
    )
    {
        // return a flux to free up the tomcat thread of waiting
        // a working thread from boundedElastic pool would subscribe on the Flux and run the lambda and return chunks .
        return Flux.defer(() -> {
            QuestionClassification classification =
                    classificationService.classify(message, history);

            // just during tests:
            System.out.println(
                    "\n=== AI CLASSIFICATION ===\n"
                            + objectMapper.writerWithDefaultPrettyPrinter()
                            .writeValueAsString(classification)
                            + "\n=========================\n"
            );

            return switch (classification.route()) {
                case GENERAL -> aiChatService.chat(message, history, role);

                case CLARIFICATION ->
                        Flux.just(classification.clarificationQuestion());

                case MEDICAL_RECORDS -> {
                    List<MedicalContextSection> context =
                            classification.retrievals().stream()
                                    .map(retrieveContext)
                                    .toList();

                    String contextJson =
                            objectMapper.writeValueAsString(context);

                    yield aiChatService.chatWithContext(
                            message,
                            contextJson,
                            history,
                            role
                    );
                }
            };
        }).subscribeOn(Schedulers.boundedElastic());
    }



}