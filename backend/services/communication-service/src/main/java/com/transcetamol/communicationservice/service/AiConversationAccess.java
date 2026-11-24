package com.transcetamol.communicationservice.service;

import com.transcetamol.communicationservice.client.UserServiceClient;
import com.transcetamol.communicationservice.exception.ChatException;
import com.transcetamol.communicationservice.models.ConversationType;
import com.transcetamol.communicationservice.models.ParticipantRole;
import com.transcetamol.communicationservice.repository.AiConversationContextRepository;
import com.transcetamol.communicationservice.repository.ConversationRepository;
import com.transcetamol.communicationservice.security.ChatActor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AiConversationAccess {
    private final ChatAccessService access;
    private final ConversationRepository conversations;
    private final AiConversationContextRepository contexts;
    private final UserServiceClient users;

    public UUID requireAccess(UUID conversationId, ChatActor actor) {
        var members = access.requireMember(conversationId, actor);
        var conversation = conversations.findById(conversationId).orElseThrow(ChatException::notFound);
        if (conversation.getType() != ConversationType.AI_CHAT || members.size() != 1) {
            throw ChatException.forbidden();
        }
        if (members.getFirst().getRole() == ParticipantRole.PATIENT) {
            return null;
        }
        UUID patientId = contexts.findById(conversationId).orElseThrow(ChatException::forbidden).getPatientId();
        users.requireActive(actor.userId(), patientId);
        return patientId;
    }
}
