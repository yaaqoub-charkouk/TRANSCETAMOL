package com.transcetamol.communicationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PrivateDelivery {
    private final SimpMessagingTemplate messaging;
    private final SimpUserRegistry users;

    public void send(UUID recipientId, String destination, Object payload) {
        var user = users.getUser(recipientId.toString());
        if (user == null) return;
        for (var session : user.getSessions()) {
            try {
                // Fresh headers per session avoid multi-session header reuse in Spring 6.2.1's ordered routing.
                var headers = SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
                headers.setSessionId(session.getId());
                headers.setLeaveMutable(true);
                messaging.convertAndSendToUser(session.getId(), destination, payload,
                        headers.getMessageHeaders());
            } catch (RuntimeException failure) {
                log.warn("Private delivery failed for destination {}", destination);
            }
        }
    }
}
