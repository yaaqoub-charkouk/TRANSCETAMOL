package transcetamol.aiservice.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import transcetamol.aiservice.dto.ChatRequest;
import transcetamol.aiservice.dto.ChatStreamEvent;
import transcetamol.aiservice.dto.classification.QuestionClassification;
import transcetamol.aiservice.service.AiChatOrchestrator;
import transcetamol.aiservice.service.AiChatService;
import transcetamol.aiservice.service.ClassificationService;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
public class AiChatController {

    private final AiChatService aiChatService;
    // classifier
    private final ClassificationService classificationService;
    private final AiChatOrchestrator    aiChatOrchestrator;



    @PostMapping("/chat")
    public Map<String, String> chat(
            @Valid @RequestBody ChatRequest request,
            @RequestHeader("Authorization") String authorization
    ) {
        String answer = aiChatOrchestrator.chatForPatient(
                request.message(),
                authorization
        );

        return Map.of("answer", answer);
    }

//    @PostMapping("/chat")
//    public Map<String, String> chat(
//            @Valid @RequestBody ChatRequest request
//    ) {
//        String answer = aiChatService.chat(request.message());
//
//        return Map.of("answer", answer);
//    }


    @PostMapping(
            value = "/chat/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<ChatStreamEvent> streamChat(
            @Valid @RequestBody ChatRequest request
    ) {
        return Flux.defer(() -> aiChatService.streamChat(request.message()))
                .map(text -> new ChatStreamEvent("chunk", text))
                .concatWithValues(new ChatStreamEvent("done", ""))
                .onErrorResume(error -> Flux.just(
                        new ChatStreamEvent(
                                "error",
                                "The response was interrupted. Please try again."
                        )
                ));
    }


    @PostMapping("/classify")
    public QuestionClassification classify(
            @Valid @RequestBody ChatRequest request
    ) {
        return classificationService.classify(request.message());
    }
}
