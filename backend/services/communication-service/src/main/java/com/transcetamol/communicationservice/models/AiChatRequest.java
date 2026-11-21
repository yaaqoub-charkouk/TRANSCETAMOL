package com.transcetamol.communicationservice.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ai_chat_requests")
@Getter
@Setter
@NoArgsConstructor
public class AiChatRequest {
    public enum Status { IN_PROGRESS, COMPLETED, FAILED, CANCELLED }

    @Id
    @Column(name = "request_id", updatable = false)
    private UUID requestId;
    @Column(name = "conversation_id", nullable = false, updatable = false)
    private UUID conversationId;
    @Column(name = "actor_id", nullable = false, updatable = false)
    private UUID actorId;
    @Column(name = "user_message_id", nullable = false, updatable = false)
    private UUID userMessageId;
    @Column(name = "response_message_id")
    private UUID responseMessageId;
    @Column(name = "expires_at", nullable = false, updatable = false)
    private Instant expiresAt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;
}
