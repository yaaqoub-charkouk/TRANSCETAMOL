package transcetamol.aiservice.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import java.time.Duration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import transcetamol.aiservice.dto.ChatRequest;
import transcetamol.aiservice.dto.ChatStreamEvent;
import transcetamol.aiservice.dto.classification.QuestionClassification;
import transcetamol.aiservice.enums.external.user_service.Role;
import transcetamol.aiservice.exception.ChatStreamErrorHandler;
import transcetamol.aiservice.service.AiChatOrchestrator;
import transcetamol.aiservice.service.AiRateLimitService;
import transcetamol.aiservice.service.ClassificationService;
import transcetamol.aiservice.security.JwtRoleExtractor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
public class AiChatController {

//    private final AiChatService aiChatService;
    // classifier
    private final ClassificationService     classificationService;
    private final AiChatOrchestrator        aiChatOrchestrator;
    private final JwtRoleExtractor          jwtRoleExtractor;
    private final ChatStreamErrorHandler    chatStreamErrorHandler;
    private final AiRateLimitService        aiRateLimitService;

    @Value("${app.ai.stream-timeout}")
    private Duration streamTimeout;


    @PostMapping(
            value = "/chat",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<ChatStreamEvent> chat(
            @Valid @RequestBody ChatRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Role role = jwtRoleExtractor.extractRole(jwt);

        checkRateLimit(jwt);

        String authorization = "Bearer " + jwt.getTokenValue(); // the function now read the token and then write auth header instead of taking the header param directly


        Flux<String> answer = switch (role) {
            case PATIENT -> {
                if (request.patientId() != null) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Patient requests must not specify a patientId"
                    );
                }

                yield aiChatOrchestrator.chatForPatient(
                        request.message(),
                        request.history(),
                        authorization
                );
            }

            case DOCTOR -> {
                if (request.patientId() == null) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "patientId is required for doctor requests"
                    );
                }

                yield aiChatOrchestrator.chatForDoctor(
                        request.message(),
                        request.history(),
                        authorization,
                        request.patientId()
                );
            }

            default -> throw new AccessDeniedException("Access denied");
        };

//        return Map.of("answer", answer);
        return answer
                .timeout(streamTimeout)
                .map(text -> new ChatStreamEvent("chunk", text))
                .concatWithValues(new ChatStreamEvent("done", ""))
                .onErrorResume(error ->
                        Flux.just(chatStreamErrorHandler.handle(error))
                );
    }





//    @PostMapping(
//            value = "/chat/stream",
//            produces = MediaType.TEXT_EVENT_STREAM_VALUE
//    )
//    public Flux<ChatStreamEvent> streamChat(
//            @Valid @RequestBody ChatRequest request
//    ) {
//        return Flux.defer(() -> aiChatService.streamChat(request.message()))
//                .map(text -> new ChatStreamEvent("chunk", text))
//                .concatWithValues(new ChatStreamEvent("done", ""))
//                .onErrorResume(error -> Flux.just(
//                        new ChatStreamEvent(
//                                "error",
//                                "The response was interrupted. Please try again."
//                        )
//                ));
//    }


    @PostMapping("/classify")
    public QuestionClassification classify(
            @Valid @RequestBody ChatRequest request
    ) {
        
        return classificationService.classify(request.message(), request.history());
    }


    private void checkRateLimit(Jwt jwt) {
        if (!aiRateLimitService.allowRequest(jwt.getSubject())) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many requests. Please try again later."
            );
        }
    }
}
