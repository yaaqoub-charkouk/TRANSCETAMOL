package com.transcetamol.communicationservice.repository;

import com.transcetamol.communicationservice.models.AiConversationContext;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface AiConversationContextRepository extends JpaRepository<AiConversationContext, UUID> {}
