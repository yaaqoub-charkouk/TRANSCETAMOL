package com.transcetamol.communicationservice.repository;

import com.transcetamol.communicationservice.models.AiChatRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.UUID;

public interface AiChatRequestRepository extends JpaRepository<AiChatRequest, UUID> {
    boolean existsByConversationIdAndStatusAndExpiresAtAfter(UUID conversationId, AiChatRequest.Status status, Instant now);
}
