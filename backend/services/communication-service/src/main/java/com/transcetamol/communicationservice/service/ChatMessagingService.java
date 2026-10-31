package com.transcetamol.communicationservice.service;

import com.transcetamol.communicationservice.client.AiServiceClient;
import com.transcetamol.communicationservice.dto.ChatDtos.ChatError;
import com.transcetamol.communicationservice.dto.ChatDtos.SendMessageRequest;
import com.transcetamol.communicationservice.models.ConversationType;
import com.transcetamol.communicationservice.security.ChatActor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatMessagingService {
    private final MessageService messages;
    private final AiServiceClient ai;
    private final SimpMessagingTemplate messaging;

    // Deliberately not transactional: the patient's message commits before the external AI call.
    public void send(ChatActor actor, SendMessageRequest request) {
        var saved = messages.send(actor, request);
        if (saved.type() == ConversationType.AI_CHAT) {
            try {
                String reply = ai.reply(saved.message());
                messages.saveAi(actor, request.conversationId(), reply);
            } catch (RuntimeException e) {
                log.warn("AI reply failed for persisted message {}", saved.message().id());
                var error = new ChatError(
                        "AI_REPLY_FAILED",
                        "Your message was saved, but the AI reply is unavailable",
                        request.conversationId(),
                        saved.message().id());
                messaging.convertAndSendToUser(actor.userId().toString(), "/queue/errors", error);
            }
        }
    }
}
