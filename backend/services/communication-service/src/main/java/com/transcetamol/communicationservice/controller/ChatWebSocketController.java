package com.transcetamol.communicationservice.controller;

import com.transcetamol.communicationservice.dto.ChatDtos.CancelAiRequest;
import com.transcetamol.communicationservice.dto.ChatDtos.ChatError;
import com.transcetamol.communicationservice.dto.ChatDtos.SendMessageRequest;
import com.transcetamol.communicationservice.exception.ChatException;
import com.transcetamol.communicationservice.security.ChatActor;
import com.transcetamol.communicationservice.service.AiStreamingService;
import com.transcetamol.communicationservice.service.ChatMessagingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {
    private final ChatMessagingService chats;
    private final AiStreamingService ai;

    @MessageMapping("/chat.send")
    public void send(Principal principal, SimpMessageHeaderAccessor headers,
            @Valid @Payload SendMessageRequest request) {
        chats.send(principal, headers.getSessionId(), request);
    }

    @MessageMapping("/chat.cancel")
    public void cancel(Principal principal, @Valid @Payload CancelAiRequest request) {
        ai.cancel(ChatActor.from(principal), request);
    }

    @MessageExceptionHandler(ChatException.class)
    @SendToUser(value = "/queue/errors", broadcast = false)
    public ChatError rejected(ChatException e) {
        return new ChatError(e.getCode(), e.getMessage(), null, null);
    }

    @MessageExceptionHandler({MethodArgumentNotValidException.class, MessageConversionException.class})
    @SendToUser(value = "/queue/errors", broadcast = false)
    public ChatError invalid(Exception e) {
        return new ChatError("INVALID_MESSAGE", "Invalid message body", null, null);
    }

    @MessageExceptionHandler(Exception.class)
    @SendToUser(value = "/queue/errors", broadcast = false)
    public ChatError unexpected(Exception e) {
        return new ChatError("INTERNAL_ERROR", "Message processing failed; check history before retrying", null, null);
    }
}
