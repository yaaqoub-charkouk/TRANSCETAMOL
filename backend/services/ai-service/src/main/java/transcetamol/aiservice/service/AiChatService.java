package transcetamol.aiservice.service;



import org.springframework.beans.factory.annotation.Value;
import org.springframework.ai.chat.client.ChatClient;
import java.util.List;
import org.springframework.stereotype.Service;
import transcetamol.aiservice.dto.external.communication_service.ChatHistoryMessage;
import reactor.core.publisher.Flux;
import transcetamol.aiservice.enums.external.user_service.Role;

@Service

public class AiChatService {

    // spring ai Library
    private final ChatClient    chatClient;
    private final String        systemPrompt;
    private final String        patientPrompt;
    private final String        doctorPrompt;

    // constructor
    public AiChatService(
            ChatClient.Builder builder,
            @Value("${app.ai.system-prompt}") String systemPrompt,
            @Value("${app.ai.patient-prompt}") String patientPrompt,
            @Value("${app.ai.doctor-prompt}") String doctorPrompt
    ) {
        this.systemPrompt = systemPrompt;
        this.patientPrompt = patientPrompt;
        this.doctorPrompt = doctorPrompt;

        this.chatClient = builder
                .defaultSystem(systemPrompt)
                .build();
    }

    private String systemPromptFor(Role role) {
        String audiencePrompt = switch (role) {
            case PATIENT -> patientPrompt;
            case DOCTOR -> doctorPrompt;
            default -> throw new IllegalArgumentException(
                    "Unsupported chat role"
            );
        };

        return systemPrompt + "\n\n" + audiencePrompt;
    }



    // called in case of GENERAL ai request
    public Flux<String> chat(String message, List<ChatHistoryMessage> history, Role role) {
        return chatClient.prompt()
                .system(systemPromptFor(role))
                .messages(ChatHistoryMapper.toMessages(history))
                .user(message)
                .stream()
                .content();
    }

    // called in case of MEDICAL_RECORD ai request
    public Flux<String> chatWithContext(
            String message,
            String contextJson,
            List<ChatHistoryMessage> history,
            Role role
    ) {
        String prompt = """
            User question:
            %s

            Retrieved medical records (JSON):
            %s
            """.formatted(message, contextJson);

        return chatClient.prompt()
                .system(systemPromptFor(role))
                .messages(ChatHistoryMapper.toMessages(history))
                .user(prompt)
                .stream()
                .content();
    }




    public Flux<String> streamChat(String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }

}
