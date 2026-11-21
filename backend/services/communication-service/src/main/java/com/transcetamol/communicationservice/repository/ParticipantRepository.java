package com.transcetamol.communicationservice.repository;

import com.transcetamol.communicationservice.models.ConversationParticipant;
import com.transcetamol.communicationservice.models.ConversationParticipantId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Collection;
import java.util.UUID;

public interface ParticipantRepository extends JpaRepository<ConversationParticipant, ConversationParticipantId> {
    List<ConversationParticipant> findByConversationId(UUID conversationId);

    List<ConversationParticipant> findByConversationIdIn(Collection<UUID> conversationIds);
}
