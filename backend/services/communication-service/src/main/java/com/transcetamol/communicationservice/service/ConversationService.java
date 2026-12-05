package com.transcetamol.communicationservice.service;

import com.transcetamol.communicationservice.client.UserServiceClient;
import com.transcetamol.communicationservice.dto.ChatDtos.ConversationResponse;
import com.transcetamol.communicationservice.dto.ChatDtos.PageResponse;
import com.transcetamol.communicationservice.dto.ChatDtos.ParticipantResponse;
import com.transcetamol.communicationservice.exception.ChatException;
import com.transcetamol.communicationservice.models.AiConversationContext;
import com.transcetamol.communicationservice.models.Conversation;
import com.transcetamol.communicationservice.models.ConversationParticipant;
import com.transcetamol.communicationservice.models.ConversationType;
import com.transcetamol.communicationservice.models.ParticipantRole;
import com.transcetamol.communicationservice.repository.AiConversationContextRepository;
import com.transcetamol.communicationservice.repository.ConversationRepository;
import com.transcetamol.communicationservice.repository.ParticipantRepository;
import com.transcetamol.communicationservice.security.ChatActor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ConversationService {
    private final ConversationRepository conversations;
    private final ParticipantRepository participants;
    private final UserServiceClient users;
    private final ChatAccessService access;
    private final TransactionTemplate transactions;
    private final AiConversationContextRepository aiContexts;

    public ConversationService(ConversationRepository conversations, ParticipantRepository participants,
            UserServiceClient users, ChatAccessService access, PlatformTransactionManager manager,
            AiConversationContextRepository aiContexts) {
        this.conversations = conversations;
        this.participants = participants;
        this.users = users;
        this.access = access;
        this.transactions = new TransactionTemplate(manager);
        this.aiContexts = aiContexts;
    }

    public ConversationResponse openDoctorPatient(ChatActor actor, UUID otherId) {
        if (actor.userId().equals(otherId)) {
            throw ChatException.forbidden();
        }

        // The caller can be either side of the pair. Both profiles must exist in User Service.
        UUID doctor;
        UUID patient;
        if (actor.roles().contains(ParticipantRole.DOCTOR) && users.patientExists(otherId)) {
            doctor = actor.userId();
            patient = otherId;
            if (!users.doctorExists(doctor)) {
                throw ChatException.forbidden();
            }
        } else if (actor.roles().contains(ParticipantRole.PATIENT) && users.doctorExists(otherId)) {
            doctor = otherId;
            patient = actor.userId();
            if (!users.patientExists(patient)) {
                throw ChatException.forbidden();
            }
        } else {
            throw ChatException.forbidden();
        }

        users.requireChatAllowed(doctor, patient);
        return getOrCreate(
                "DOCTOR_PATIENT:" + doctor + ":" + patient,
                ConversationType.DOCTOR_PATIENT,
                Map.of(doctor, ParticipantRole.DOCTOR, patient, ParticipantRole.PATIENT));
    }

    public ConversationResponse openAi(ChatActor actor) {
        actor.require(ParticipantRole.PATIENT);
        if (!users.patientExists(actor.userId())) {
            throw ChatException.forbidden();
        }
        return getOrCreate(
                "AI_CHAT:" + actor.userId(),
                ConversationType.AI_CHAT,
                Map.of(actor.userId(), ParticipantRole.PATIENT));
    }

    private ConversationResponse getOrCreate(String key, ConversationType type, Map<UUID, ParticipantRole> members) {
        return getOrCreate(key, type, members, null);
    }

    public ConversationResponse openAiForPatient(ChatActor actor, UUID patientId) {
        actor.require(ParticipantRole.DOCTOR);
        if (!users.doctorExists(actor.userId()) || !users.patientExists(patientId)) throw ChatException.forbidden();
        users.requireActive(actor.userId(), patientId);
        return getOrCreate("AI_CHAT:DOCTOR:" + actor.userId() + ":" + patientId,
                ConversationType.AI_CHAT, Map.of(actor.userId(), ParticipantRole.DOCTOR), patientId);
    }

    private ConversationResponse getOrCreate(String key, ConversationType type, Map<UUID, ParticipantRole> members, UUID patientId) {
        try {
            return transactions.execute(status -> {
                var existing = conversations.findByConversationKey(key);
                if (existing.isPresent()) {
                    return response(existing.get());
                }

                var conversation = new Conversation();
                conversation.setType(type);
                conversation.setConversationKey(key);
                conversations.saveAndFlush(conversation);

                for (var member : members.entrySet()) {
                    participants.save(new ConversationParticipant(
                            conversation.getId(), member.getKey(), member.getValue()));
                }
                participants.flush();
                if (patientId != null) {
                    var context = new AiConversationContext();
                    context.setConversationId(conversation.getId());
                    context.setPatientId(patientId);
                    aiContexts.saveAndFlush(context);
                }
                return response(conversation);
            });
        } catch (DataIntegrityViolationException collision) {
            // Another request may have created this pair first. The failed transaction
            // must finish rolling back before we can read that request's conversation.
            return transactions.execute(status -> conversations.findByConversationKey(key)
                    .map(this::response)
                    .orElseThrow(() -> collision));
        }
    }

    public ConversationResponse get(ChatActor actor, UUID id) {
        return transactions.execute(status -> {
            access.requireMember(id, actor);
            return response(conversations.findById(id).orElseThrow(ChatException::notFound));
        });
    }

    public PageResponse<ConversationResponse> list(ChatActor actor, int page, int size) {
        return transactions.execute(status -> {
            Pageable pagination = page(page, size, Sort.by(Sort.Direction.DESC, "updatedAt", "id"));
            Page<Conversation> results = conversations.findForUser(actor.userId(), pagination);
            var members = loadParticipants(results.getContent());
            return PageResponse.from(results.map(conversation -> response(
                    conversation, members.getOrDefault(conversation.getId(), List.of()))));
        });
    }

    public static Pageable page(int page, int size, Sort sort) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ChatException(HttpStatus.BAD_REQUEST, "INVALID_PAGE",
                    "page must be >= 0; size must be between 1 and 100");
        }
        return PageRequest.of(page, size, sort);
    }

    public List<ConversationResponse> listDoctorPatient(ChatActor actor) {
        return transactions.execute(status -> {
            var results = conversations.findDoctorPatientForUser(actor.userId());
            var members = loadParticipants(results);
            return results.stream()
                    .map(conversation -> response(conversation,
                            members.getOrDefault(conversation.getId(), List.of())))
                    .toList();
        });
    }

    private Map<UUID, List<ParticipantResponse>> loadParticipants(List<Conversation> results) {
        if (results.isEmpty()) {
            return Map.of();
        }
        var ids = results.stream().map(Conversation::getId).toList();
        // Fetch participants once for the entire list, then group them by conversation.
        return participants.findByConversationIdIn(ids).stream()
                .collect(Collectors.groupingBy(ConversationParticipant::getConversationId,
                        Collectors.mapping(participant -> new ParticipantResponse(
                                participant.getUserId(), participant.getRole(), participant.getJoinedAt()),
                                Collectors.toList())));
    }

    private ConversationResponse response(Conversation conversation) {
        var members = participants.findByConversationId(conversation.getId()).stream()
                .map(participant -> new ParticipantResponse(
                        participant.getUserId(), participant.getRole(), participant.getJoinedAt()))
                .toList();
        return response(conversation, members);
    }

    private ConversationResponse response(Conversation conversation, List<ParticipantResponse> members) {
        return new ConversationResponse(conversation.getId(), conversation.getType(), members,
                conversation.getCreatedAt(), conversation.getUpdatedAt());
    }
}
