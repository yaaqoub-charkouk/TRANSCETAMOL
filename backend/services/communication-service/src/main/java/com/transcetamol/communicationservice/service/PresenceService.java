package com.transcetamol.communicationservice.service;

import com.transcetamol.communicationservice.client.UserServiceClient;
import com.transcetamol.communicationservice.exception.ChatException;
import com.transcetamol.communicationservice.security.ChatActor;
import com.transcetamol.communicationservice.security.StompSecurityInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PresenceService {
    private final UserServiceClient users;
    private final SimpUserRegistry sessions;
    private final StompSecurityInterceptor authentication;
    public record Presence(UUID userId, boolean online) {}

    public List<Presence> get(JwtAuthenticationToken caller, List<UUID> userIds) {
        ChatActor.from(caller);
        if (userIds == null || userIds.isEmpty() || userIds.size() > 100 || userIds.stream().anyMatch(java.util.Objects::isNull))
            throw new ChatException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Supply 1 to 100 user IDs");
        var targets = userIds.stream().distinct().toList();
        users.requireAcceptedFriends(targets, caller.getToken().getTokenValue());
        return targets.stream().map(id -> {
            var user = sessions.getUser(id.toString());
            boolean online = user != null && user.getSessions().stream().anyMatch(s -> authentication.mayDeliver(s.getId()));
            return new Presence(id, online);
        }).toList();
    }
}
