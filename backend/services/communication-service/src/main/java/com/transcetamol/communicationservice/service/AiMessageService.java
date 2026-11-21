package com.transcetamol.communicationservice.service;

import com.transcetamol.communicationservice.client.AiServiceClient.ChatRequest;
import com.transcetamol.communicationservice.client.AiServiceClient.HistoryEntry;
import com.transcetamol.communicationservice.config.ChatProperties;
import com.transcetamol.communicationservice.dto.ChatDtos.MessageResponse;
import com.transcetamol.communicationservice.dto.ChatDtos.SendMessageRequest;
import com.transcetamol.communicationservice.exception.ChatException;
import com.transcetamol.communicationservice.models.AiChatRequest;
import com.transcetamol.communicationservice.models.Conversation;
import com.transcetamol.communicationservice.models.Message;
import com.transcetamol.communicationservice.models.SenderType;
import com.transcetamol.communicationservice.repository.AiChatRequestRepository;
import com.transcetamol.communicationservice.repository.ConversationRepository;
import com.transcetamol.communicationservice.repository.MessageRepository;
import com.transcetamol.communicationservice.security.ChatActor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AiMessageService {
    private final AiConversationAccess access;
    private final ConversationRepository conversations;
    private final MessageRepository messages;
    private final AiChatRequestRepository requests;
    private final ChatProperties properties;
    private final ApplicationEventPublisher events;

    @Transactional
    public ChatRequest prepare(ChatActor actor, SendMessageRequest input, Instant tokenExpiry) {
        if (input.requestId() == null) {
            throw new ChatException(HttpStatus.BAD_REQUEST, "REQUEST_ID_REQUIRED", "AI messages require a requestId UUID");
        }
        if (input.content() == null || input.content().isBlank() || input.content().length() > 10000) {
            throw new ChatException(HttpStatus.BAD_REQUEST, "INVALID_MESSAGE", "Message content must contain 1 to 10000 characters");
        }
        UUID patientId = access.requireAccess(input.conversationId(), actor);
        var conversation = conversations.lockById(input.conversationId()).orElseThrow(ChatException::notFound);
        Instant now = Instant.now();
        if (!tokenExpiry.isAfter(now)) {
            throw ChatException.forbidden();
        }
        if (requests.existsById(input.requestId())) {
            throw new ChatException(HttpStatus.CONFLICT, "AI_REQUEST_EXISTS", "This requestId was already used; check conversation history");
        }
        if (requests.existsByConversationIdAndStatusAndExpiresAtAfter(conversation.getId(), AiChatRequest.Status.IN_PROGRESS, now)) {
            throw new ChatException(HttpStatus.CONFLICT, "AI_REQUEST_IN_PROGRESS", "Wait for or cancel the current AI request");
        }
        var previous = new ArrayList<>(messages.findByConversationId(conversation.getId(),
                PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt", "id"))).getContent());
        Collections.reverse(previous);
        var history = previous.stream().map(message -> new HistoryEntry(message.getSenderType().name(), historyContent(message.getContent()))).toList();
        var userMessage = save(conversation, actor.userId(), SenderType.USER, input.content().trim());
        var request = new AiChatRequest();
        request.setRequestId(input.requestId());
        request.setConversationId(conversation.getId());
        request.setActorId(actor.userId());
        request.setUserMessageId(userMessage.getId());
        request.setStatus(AiChatRequest.Status.IN_PROGRESS);
        Instant deadline = now.plus(properties.getAiMaxDuration());
        request.setExpiresAt(deadline.isBefore(tokenExpiry) ? deadline : tokenExpiry);
        requests.saveAndFlush(request);
        events.publishEvent(new MessageService.MessageCommitted(MessageResponse.from(userMessage), List.of(actor.userId())));
        return new ChatRequest(userMessage.getContent(), history, patientId);
    }

    @Transactional
    public MessageResponse complete(ChatActor actor, UUID conversationId, UUID requestId, String content) {
        access.requireAccess(conversationId, actor);
        var conversation = conversations.lockById(conversationId).orElseThrow(ChatException::notFound);
        var request = owned(actor, conversationId, requestId);
        if (request.getStatus() == AiChatRequest.Status.COMPLETED) {
            return MessageResponse.from(messages.findById(request.getResponseMessageId()).orElseThrow(ChatException::notFound));
        }
        if (request.getStatus() != AiChatRequest.Status.IN_PROGRESS || !request.getExpiresAt().isAfter(Instant.now())) {
            throw new IllegalStateException("AI request is no longer active");
        }
        if (content.isBlank() || content.length() > properties.getAiMaxAnswerCharacters()) {
            throw new IllegalStateException("Invalid completed AI answer");
        }
        var message = save(conversation, null, SenderType.AI, content);
        request.setResponseMessageId(message.getId());
        request.setStatus(AiChatRequest.Status.COMPLETED);
        return MessageResponse.from(message);
    }

    @Transactional
    public void stop(ChatActor actor, UUID conversationId, UUID requestId, AiChatRequest.Status status) {
        conversations.lockById(conversationId).orElseThrow(ChatException::notFound);
        var request = owned(actor, conversationId, requestId);
        if (request.getStatus() == AiChatRequest.Status.IN_PROGRESS) {
            request.setStatus(status);
        }
    }

    private String historyContent(String content) {
        String normalized = content.strip();
        if (normalized.length() <= 10000) return normalized;
        String marker = "\n[Earlier answer truncated for AI history]";
        int end = 10000 - marker.length();
        if (Character.isHighSurrogate(normalized.charAt(end - 1))) end--;
        return normalized.substring(0, end) + marker;
    }

    private AiChatRequest owned(ChatActor actor, UUID conversationId, UUID requestId) {
        return requests.findById(requestId)
                .filter(request -> request.getConversationId().equals(conversationId) && request.getActorId().equals(actor.userId()))
                .orElseThrow(ChatException::notFound);
    }

    private Message save(Conversation conversation, UUID senderId, SenderType senderType, String content) {
        var message = new Message();
        message.setConversationId(conversation.getId());
        message.setSenderId(senderId);
        message.setSenderType(senderType);
        message.setContent(content);
        messages.saveAndFlush(message);
        conversation.setUpdatedAt(message.getCreatedAt());
        return message;
    }
}
