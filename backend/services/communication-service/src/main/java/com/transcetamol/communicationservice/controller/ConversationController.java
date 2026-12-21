package com.transcetamol.communicationservice.controller;

import com.transcetamol.communicationservice.dto.ChatDtos.ConversationResponse;
import com.transcetamol.communicationservice.dto.ChatDtos.ConversationListResponse;
import com.transcetamol.communicationservice.dto.ChatDtos.MessageResponse;
import com.transcetamol.communicationservice.dto.ChatDtos.PageResponse;
import com.transcetamol.communicationservice.dto.ChatDtos.ReadRequest;
import com.transcetamol.communicationservice.dto.ChatDtos.ReadResponse;
import com.transcetamol.communicationservice.security.ChatActor;
import com.transcetamol.communicationservice.service.ConversationService;
import com.transcetamol.communicationservice.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat/conversations")
public class ConversationController {
    private final ConversationService conversations;
    private final MessageService messages;

    @PostMapping("/doctor-patient/{userId}")
    public ConversationResponse openDoctorPatient(Principal principal, @PathVariable UUID userId) {
        return conversations.openDoctorPatient(ChatActor.from(principal), userId);
    }

    @PostMapping("/ai")
    public ConversationResponse openAi(Principal principal) {
        return conversations.openAi(ChatActor.from(principal));
    }

    @GetMapping
    public PageResponse<ConversationResponse> list(
            Principal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return conversations.list(ChatActor.from(principal), page, size);
    }

    @PostMapping("/ai/patients/{patientId}")
    public ConversationResponse openAiForPatient(Principal principal, @PathVariable UUID patientId) {
        return conversations.openAiForPatient(ChatActor.from(principal), patientId);
    }

    @GetMapping("/{conversationId}")
    public ConversationResponse get(Principal principal, @PathVariable UUID conversationId) {
        return conversations.get(ChatActor.from(principal), conversationId);
    }

    @GetMapping("/doctor-patient")
    public ConversationListResponse listDoctorPatient(Principal principal) {
        return conversations.doctorPatientSummary(ChatActor.from(principal));
    }

    @GetMapping("/{conversationId}/messages")
    public PageResponse<MessageResponse> history(
            Principal principal,
            @PathVariable UUID conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return messages.history(ChatActor.from(principal), conversationId, page, size);
    }

    @PutMapping("/{conversationId}/read")
    public ReadResponse read(
            Principal principal,
            @PathVariable UUID conversationId,
            @RequestBody(required = false) ReadRequest request) {
        UUID throughMessageId = request == null ? null : request.throughMessageId();
        return messages.markRead(ChatActor.from(principal), conversationId, throughMessageId);
    }
}
