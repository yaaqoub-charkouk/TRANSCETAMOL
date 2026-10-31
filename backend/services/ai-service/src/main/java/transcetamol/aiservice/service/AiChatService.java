package transcetamol.aiservice.service;



import org.springframework.beans.factory.annotation.Value;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service

public class AiChatService {

    private final ChatClient chatClient;
    // apring ai Library


    // constructor
    public AiChatService(
            ChatClient.Builder builder,
            @Value("${app.ai.system-prompt}") String systemPrompt
    ) {
        this.chatClient = builder
                .defaultSystem(systemPrompt)
                .build();
    }




    public String chat(String message){
        return chatClient.prompt()
                .user(message)
                .call()
                .content();

    }


    public Flux<String> streamChat(String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }


    public String chatWithContext(String message, String contextJson) {
        String prompt = """
            User question:
            %s

            Retrieved medical records (JSON):
            %s
            """.formatted(message, contextJson);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }


}
