package com.transcetamol.communicationservice.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.UUID;

@Entity
@Table(name = "ai_conversation_contexts")
@Getter
@Setter
@NoArgsConstructor
public class AiConversationContext {
    @Id
    @Column(name = "conversation_id", updatable = false)
    private UUID conversationId;

    @Column(name = "patient_id", nullable = false, updatable = false)
    private UUID patientId;
}
