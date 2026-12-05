package com.transcetamol.communicationservice.service;

import com.transcetamol.communicationservice.client.UserServiceClient;
import com.transcetamol.communicationservice.exception.ChatException;
import com.transcetamol.communicationservice.models.ConversationParticipant;
import com.transcetamol.communicationservice.models.ParticipantRole;
import com.transcetamol.communicationservice.repository.ParticipantRepository;
import com.transcetamol.communicationservice.security.ChatActor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatAccessService {
    private final ParticipantRepository participants;
    private final UserServiceClient users;

    public List<ConversationParticipant> requireMember(UUID conversationId, ChatActor actor) {
        List<ConversationParticipant> members = participants.findByConversationId(conversationId);
        // Use the same 404 for missing conversations and non-members, avoiding information leaks.
        var member = members.stream()
                .filter(participant -> participant.getUserId().equals(actor.userId()))
                .findFirst()
                .orElseThrow(ChatException::notFound);
        actor.require(member.getRole());
        return members;
    }

    public void requireChatAllowed(List<ConversationParticipant> members) {
        UUID doctor = member(members, ParticipantRole.DOCTOR);
        UUID patient = member(members, ParticipantRole.PATIENT);
        users.requireChatAllowed(doctor, patient);
    }

    private UUID member(List<ConversationParticipant> members, ParticipantRole role) {
        return members.stream()
                .filter(participant -> participant.getRole() == role)
                .map(ConversationParticipant::getUserId)
                .findFirst()
                .orElseThrow(ChatException::forbidden);
    }
}
