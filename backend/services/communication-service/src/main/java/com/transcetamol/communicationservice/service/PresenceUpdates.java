package com.transcetamol.communicationservice.service;

import com.transcetamol.communicationservice.security.StompSecurityInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import java.time.Instant;
import java.util.*;

@Component
@Slf4j
public class PresenceUpdates {
    public record Update(UUID userId, boolean online) {}
    private record Session(UUID userId, String role, Instant expiresAt) {}
    private final Map<String, Session> connected = new HashMap<>();
    private final PrivateDelivery delivery;
    private final StompSecurityInterceptor authentication;
    private final PresenceFriendClient friends;

    public PresenceUpdates(PrivateDelivery delivery, StompSecurityInterceptor authentication, PresenceFriendClient friends) {
        this.delivery = delivery;
        this.authentication = authentication;
        this.friends = friends;
    }

    @EventListener
    public synchronized void connected(SessionConnectedEvent event) {
        var frame = StompHeaderAccessor.wrap(event.getMessage());
        if (!(frame.getUser() instanceof JwtAuthenticationToken auth) || frame.getSessionId() == null) return;
        connected(frame.getSessionId(), auth);
    }

    public synchronized void connected(String sessionId, JwtAuthenticationToken auth) {
        var roles = auth.getAuthorities();
        String role = roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR")) ? "DOCTOR"
                : roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT")) ? "PATIENT" : null;
        if (role == null) return;
        UUID id = UUID.fromString(auth.getToken().getSubject());
        boolean alreadyOnline = isOnline(id);
        connected.put(sessionId, new Session(id, role, auth.getToken().getExpiresAt()));
        if (!alreadyOnline) publish(id, role, true);
    }

    @EventListener
    public synchronized void disconnected(SessionDisconnectEvent event) {
        disconnected(event.getSessionId());
    }

    public synchronized void disconnected(String sessionId) {
        Session session = connected.remove(sessionId);
        if (session != null && !isOnline(session.userId())) publish(session.userId(), session.role(), false);
    }

    @org.springframework.scheduling.annotation.Scheduled(fixedDelay = 10000)
    public synchronized void expire() {
        var expired = connected.entrySet().stream().filter(e -> !authentication.mayDeliver(e.getKey()))
                .map(Map.Entry::getKey).toList();
        for (String sessionId : expired) {
            Session session = connected.remove(sessionId);
            if (session != null && !isOnline(session.userId())) publish(session.userId(), session.role(), false);
        }
    }

    private boolean isOnline(UUID id) {
        return connected.values().stream().anyMatch(s -> s.userId().equals(id) && s.expiresAt().isAfter(Instant.now()));
    }

    private void publish(UUID id, String role, boolean online) {
        try {
            for (UUID friend : friends.accepted(id, role)) delivery.send(friend, "/queue/presence", new Update(id, online));
        } catch (RuntimeException failure) {
            log.warn("Presence update could not be delivered for user {}", id);
        }
    }

}
