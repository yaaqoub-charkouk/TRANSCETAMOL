package com.transcetamol.communicationservice.service;

import com.transcetamol.communicationservice.dto.ChatDtos.SendMessageRequest;
import com.transcetamol.communicationservice.models.ConversationType;
import com.transcetamol.communicationservice.security.ChatActor;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.security.Principal;

@Service
@RequiredArgsConstructor
public class ChatMessagingService {
    private final MessageService messages;
    private final ConversationService conversations;
    private final AiStreamingService ai;

    public void send(Principal principal, String sessionId, SendMessageRequest request) {
        var actor = ChatActor.from(principal);
        var conversation = conversations.get(actor, request.conversationId());
        if (conversation.type() == ConversationType.AI_CHAT) {
            ai.start((JwtAuthenticationToken) principal, sessionId, request);
        } else {
            messages.send(actor, request);
        }
    }
}
