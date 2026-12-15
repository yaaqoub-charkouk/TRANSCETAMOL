package com.transcetamol.communicationservice.dto;

import com.transcetamol.communicationservice.models.ConversationType;
import com.transcetamol.communicationservice.models.Message;
import com.transcetamol.communicationservice.models.ParticipantRole;
import com.transcetamol.communicationservice.models.SenderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class ChatDtos {
    private ChatDtos() {}

    // A record is a data carrier: Java generates the constructor and field accessors.
    // Requests contain no sender identity; that comes from the authenticated principal.
    public record SendMessageRequest(
            @NotNull UUID conversationId,
            @NotBlank @Size(max = 10000) String content,
            UUID requestId) {
        public SendMessageRequest(UUID conversationId, String content) {
            this(conversationId, content, null);
        }
    }

    public record CancelAiRequest(@NotNull UUID conversationId, @NotNull UUID requestId) {}

    public record ReadRequest(UUID throughMessageId) {}

    public record ReadResponse(int updatedMessages, Instant readAt) {}

    public record ReadReceipt(UUID conversationId, UUID readerId,
                              List<UUID> messageIds, Instant readAt) {}

    public record ParticipantResponse(UUID userId, ParticipantRole role, Instant joinedAt,
                                      String firstName, String lastName, UUID profilePictureId) {}

    public record ConversationResponse(
            UUID id,
            ConversationType type,
            List<ParticipantResponse> participants,
            Instant createdAt,
            Instant updatedAt,
            MessageResponse lastMessage,
            long totalUnreadMessages) {}

    public record ConversationListResponse(List<ConversationResponse> conversations,
                                           long totalUnreadMessages) {}

    public record MessageResponse(
            UUID id,
            UUID conversationId,
            UUID senderId,
            SenderType senderType,
            String content,
            Instant createdAt,
            Instant readAt) {

        public static MessageResponse from(Message message) {
            return new MessageResponse(
                    message.getId(), message.getConversationId(), message.getSenderId(),
                    message.getSenderType(), message.getContent(), message.getCreatedAt(), message.getReadAt());
        }
    }

    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
        public static <T> PageResponse<T> from(Page<T> page) {
            return new PageResponse<>(
                    page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
        }
    }

    public record ChatError(String code, String message, UUID conversationId, UUID persistedMessageId) {}
}
