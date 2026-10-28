package com.transcetamol.communicationservice.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@IdClass(ConversationParticipantId.class)
@Table(name = "conversation_participants", indexes = {
    @Index(name = "idx_conversation_participants_user_id_conversation_id", columnList = "user_id,conversation_id")
})
public class ConversationParticipant {
    @Id
    @Column(name = "conversation_id")
    private UUID conversationId;

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", insertable = false, updatable = false,
        foreignKey = @ForeignKey(name = "fk_participants_conversation"))
    private Conversation conversation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ParticipantRole role;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    @PrePersist
    void initialize() {
        joinedAt = Instant.now();
    }

    public ConversationParticipant(UUID conversationId, UUID userId, ParticipantRole role) {
        this.conversationId = conversationId;
        this.userId = userId;
        this.role = role;
    }
}
