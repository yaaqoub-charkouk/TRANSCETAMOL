package transcetamol.aiservice.service;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import transcetamol.aiservice.dto.external.communication_service.ChatHistoryMessage;

import java.util.List;

public final class ChatHistoryMapper {

    private ChatHistoryMapper() {}

    public static List<Message> toMessages(List<ChatHistoryMessage> history) {

        return history.stream()
                .<Message>map(
                        entry ->
                        switch (entry.senderType())
                        {
                            case USER -> new UserMessage(entry.content());
                            case AI -> new AssistantMessage(entry.content());
                        })
                .toList();
    }

}
