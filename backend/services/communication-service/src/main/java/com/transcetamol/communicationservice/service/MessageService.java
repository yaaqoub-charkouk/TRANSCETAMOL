package com.transcetamol.communicationservice.service;

import com.transcetamol.communicationservice.dto.ChatDtos.MessageResponse;
import com.transcetamol.communicationservice.dto.ChatDtos.PageResponse;
import com.transcetamol.communicationservice.dto.ChatDtos.ReadResponse;
import com.transcetamol.communicationservice.dto.ChatDtos.ReadReceipt;
import com.transcetamol.communicationservice.dto.ChatDtos.SendMessageRequest;
import com.transcetamol.communicationservice.exception.ChatException;
import com.transcetamol.communicationservice.models.Conversation;
import com.transcetamol.communicationservice.models.ConversationParticipant;
import com.transcetamol.communicationservice.models.ConversationType;
import com.transcetamol.communicationservice.models.Message;
import com.transcetamol.communicationservice.models.SenderType;
import com.transcetamol.communicationservice.repository.ConversationRepository;
import com.transcetamol.communicationservice.repository.MessageRepository;
import com.transcetamol.communicationservice.security.ChatActor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final ConversationRepository conversations;
    private final MessageRepository messages;
    private final ChatAccessService access;
    private final ApplicationEventPublisher events;

    public record SavedMessage(MessageResponse message, ConversationType type) {}
    public record ReadCommitted(ReadReceipt receipt, List<UUID> recipients) {}
    public record MessageCommitted(MessageResponse message, List<UUID> recipients) {}

    @Transactional
    public SavedMessage send(ChatActor actor, SendMessageRequest request) {
        validateContent(request.content());
        var members = access.requireMember(request.conversationId(), actor);

        // Serialize writes within this conversation so message order and read markers agree.
        var conversation = conversations.lockById(request.conversationId()).orElseThrow(ChatException::notFound);
        if (conversation.getType() == ConversationType.DOCTOR_PATIENT) {
            access.requireChatAllowed(members);
        } else {
            throw new ChatException(HttpStatus.BAD_REQUEST, "AI_STREAM_REQUIRED", "Use the AI streaming flow for AI messages");
        }

        MessageResponse message = save(conversation, actor.userId(), SenderType.USER, request.content().trim(), members);
        return new SavedMessage(message, conversation.getType());
    }

    private MessageResponse save(Conversation conversation, UUID senderId, SenderType senderType,
            String content, List<ConversationParticipant> members) {
        var message = new Message();
        message.setConversationId(conversation.getId());
        message.setSenderId(senderId);
        message.setSenderType(senderType);
        message.setContent(content);
        messages.saveAndFlush(message);
        conversation.setUpdatedAt(message.getCreatedAt());
        var response = MessageResponse.from(message);
        List<UUID> recipients = members.stream()
                .map(ConversationParticipant::getUserId)
                .toList();
        // MessageDelivery waits for this transaction to commit before sending to WebSocket clients.
        events.publishEvent(new MessageCommitted(response, recipients));
        return response;
    }

    @Transactional(readOnly = true)
    public PageResponse<MessageResponse> history(ChatActor actor, UUID conversationId, int page, int size) {
        access.requireMember(conversationId, actor);
        Pageable pagination = ConversationService.page(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        Page<Message> results = messages.findByConversationId(conversationId, pagination);
        return PageResponse.from(results.map(MessageResponse::from));
    }

    @Transactional
    public ReadResponse markRead(ChatActor actor, UUID conversationId, UUID throughMessageId) {
        var members = access.requireMember(conversationId, actor);
        conversations.lockById(conversationId).orElseThrow(ChatException::notFound);
        Instant now = Instant.now();
        int updated;
        List<UUID> readIds;
        if (throughMessageId == null) {
            // No marker: mark incoming messages that existed when this operation started.
            readIds = messages.findIncomingUnreadIds(conversationId, actor.userId(), now, null);
            updated = messages.markIncomingRead(conversationId, actor.userId(), now, now);
        } else {
            // A marker must belong to this conversation, not just be a valid message ID.
            var last = messages.findByIdAndConversationId(throughMessageId, conversationId)
                    .orElseThrow(ChatException::notFound);
            readIds = messages.findIncomingUnreadIds(conversationId, actor.userId(), last.getCreatedAt(), last.getId());
            updated = messages.markIncomingReadThrough(conversationId, actor.userId(), last.getCreatedAt(), last.getId(), now);
        }
        if (updated > 0) {
            var receipt = new ReadReceipt(conversationId, actor.userId(), List.copyOf(readIds), now);
            var recipients = members.stream().map(ConversationParticipant::getUserId).toList();
            events.publishEvent(new ReadCommitted(receipt, recipients));
        }
        return new ReadResponse(updated, now);
    }

    private void validateContent(String content) {
        if (content == null || content.isBlank() || content.length() > 10000) {
            throw new ChatException(HttpStatus.BAD_REQUEST, "INVALID_MESSAGE", "Message content must contain 1 to 10000 characters");
        }
    }
}
