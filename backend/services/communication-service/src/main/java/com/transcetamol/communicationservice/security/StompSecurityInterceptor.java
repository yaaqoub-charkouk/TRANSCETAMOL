package com.transcetamol.communicationservice.security;

import com.transcetamol.communicationservice.exception.ChatException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
@Slf4j
public class StompSecurityInterceptor implements ChannelInterceptor {
    private final JwtDecoder decoder;
    private final KeycloakAuthorities authorities;
    private final Map<String, Instant> expiresBySession = new ConcurrentHashMap<>();
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        try {
            return authorize(message);
        } catch (RuntimeException failure) {
            var headers = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
            log.warn("Rejected STOMP command {}", headers == null ? "UNKNOWN" : headers.getCommand());
            throw failure;
        }
    }

    private Message<?> authorize(Message<?> message) {
        var headers = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (headers == null) {
            throw ChatException.forbidden();
        }
        StompCommand command = headers.getCommand();

        // The WebSocket upgrade opens the transport. STOMP CONNECT supplies the bearer token.
        if (command == StompCommand.CONNECT) {
            String authorization = headers.getFirstNativeHeader("Authorization");
            if (authorization == null || !authorization.startsWith("Bearer ")) {
                throw ChatException.forbidden();
            }
            try {
                Jwt jwt = decoder.decode(authorization.substring(7));
                var auth = new JwtAuthenticationToken(jwt, authorities.convert(jwt), jwt.getSubject());
                var actor = ChatActor.from(auth);
                headers.setUser(new JwtAuthenticationToken(jwt, auth.getAuthorities(), actor.userId().toString()));
                expiresBySession.put(headers.getSessionId(), jwt.getExpiresAt());
                return message;
            } catch (JwtException | IllegalArgumentException e) {
                throw ChatException.forbidden();
            }
        }

        if (command == StompCommand.DISCONNECT) {
            if (headers.getSessionId() != null) {
                expiresBySession.remove(headers.getSessionId());
            }
            return message;
        }

        // Later frames reuse that principal, but must still have an unexpired token.
        ChatActor.from(headers.getUser());
        if (command == StompCommand.SEND) {
            if (!"/app/chat.send".equals(headers.getDestination())) {
                throw ChatException.forbidden();
            }
        } else if (command == StompCommand.SUBSCRIBE) {
            if (!Set.of("/user/queue/messages", "/user/queue/errors").contains(headers.getDestination())) {
                throw ChatException.forbidden();
            }
        } else if (command != StompCommand.UNSUBSCRIBE && headers.getMessageType() != SimpMessageType.HEARTBEAT) {
            throw ChatException.forbidden();
        }
        return message;
    }

    public void disconnected(String sessionId) {
        expiresBySession.remove(sessionId);
    }

    public boolean mayDeliver(String sessionId) {
        Instant expires = expiresBySession.get(sessionId);
        return expires != null && expires.isAfter(Instant.now());
    }
}
