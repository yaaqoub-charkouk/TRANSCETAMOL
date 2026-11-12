package transcetamol.aiservice.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import java.util.List;
import org.springframework.stereotype.Service;
import transcetamol.aiservice.dto.external.communication_service.ChatHistoryMessage;
import transcetamol.aiservice.dto.classification.QuestionClassification;




@Service
public class ClassificationService {

    private final ChatClient chatClient;
    private final ClassificationValidator validator;

    public ClassificationService(
            ChatClient.Builder builder,
            ClassificationValidator validator,
            @Value("${app.ai.classification-prompt}") String prompt
    )
    {
        this.chatClient = builder
                .defaultSystem(prompt)
                .build();

        this.validator = validator;
    }



    public QuestionClassification classify(String message, List<ChatHistoryMessage> history)
    {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Message must not be blank."
            );
        }

        QuestionClassification result = chatClient.prompt()
                .messages(ChatHistoryMapper.toMessages(history))
                .user(message)
                .call()
                .entity(QuestionClassification.class);

        validator.validate(result);

        return result;
    }
}