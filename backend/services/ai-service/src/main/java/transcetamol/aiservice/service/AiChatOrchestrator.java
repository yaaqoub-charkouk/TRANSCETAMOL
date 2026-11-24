package transcetamol.aiservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import transcetamol.aiservice.dto.ChatStreamEvent;
import transcetamol.aiservice.dto.external.communication_service.ChatHistoryMessage;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;
import tools.jackson.databind.ObjectMapper;

import transcetamol.aiservice.dto.classification.QuestionClassification;
import transcetamol.aiservice.dto.classification.RetrievalRequest;
import transcetamol.aiservice.dto.context.MedicalContextSection;
import transcetamol.aiservice.dto.source.MedicalSource;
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

    private final MedicalSourceMapper medicalSourceMapper; // returning sources also .


    public Flux<ChatStreamEvent> chatForPatient(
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

    public Flux<ChatStreamEvent> chatForDoctor(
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

    private Flux<ChatStreamEvent> processChat(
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
                case GENERAL -> aiChatService.chat(message, history, role)
                        .map(text -> new ChatStreamEvent("chunk", text));

                case CLARIFICATION -> Flux.just(
                        new ChatStreamEvent(
                                "chunk",
                                classification.clarificationQuestion()
                        )
                );

                case MEDICAL_RECORDS -> {
                    // 1. retrieve medical records.
                    List<MedicalContextSection> context =
                            classification.retrievals().stream()
                                    .map(retrieveContext)
                                    .toList();

                    // 2. convert the retrieved records into references.
                    List<MedicalSource> sources = context.stream()
                            .flatMap(section ->
                                    medicalSourceMapper.fromSection(section).stream())
                            .distinct()
                            .toList();


                    String contextJson =
                            objectMapper.writeValueAsString(context);

                    String sourcesJson =
                            objectMapper.writeValueAsString(sources);

                    // 4. send answer chunks, followed by sources.
                    yield aiChatService.chatWithContext(
                                    message,
                                    contextJson,
                                    history,
                                    role
                            )
                            .map(text -> new ChatStreamEvent("chunk", text))
                            .concatWithValues(
                                    new ChatStreamEvent("sources", sourcesJson)
                            );
                }
            };
        }).subscribeOn(Schedulers.boundedElastic());
    }



}