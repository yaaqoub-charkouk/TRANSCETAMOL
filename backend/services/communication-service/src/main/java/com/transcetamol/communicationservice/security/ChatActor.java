package com.transcetamol.communicationservice.security;

import com.transcetamol.communicationservice.exception.ChatException;
import com.transcetamol.communicationservice.models.ParticipantRole;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.security.Principal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public record ChatActor(UUID userId, Set<ParticipantRole> roles) {
    public static ChatActor from(Principal principal) {
        return parse(principal, false);
    }

    public static UUID deliveryUserId(Principal principal) {
        return parse(principal, true).userId();
    }

    private static ChatActor parse(Principal principal, boolean allowSecretary) {
        if (!(principal instanceof JwtAuthenticationToken auth) || !auth.isAuthenticated()) {
            throw ChatException.forbidden();
        }
        if (auth.getToken().getExpiresAt() == null || !auth.getToken().getExpiresAt().isAfter(Instant.now())) {
            throw ChatException.forbidden();
        }
        try {
            String subject = auth.getToken().getSubject();
            if (subject == null) {
                throw ChatException.forbidden();
            }
            UUID id = UUID.fromString(subject);
            // UUID.fromString also accepts abbreviated forms. Our user IDs must be full UUIDs.
            if (!id.toString().equalsIgnoreCase(subject)) {
                throw ChatException.forbidden();
            }

            Set<ParticipantRole> roles = new HashSet<>();
            for (var authority : auth.getAuthorities()) {
                for (ParticipantRole role : ParticipantRole.values()) {
                    if (authority.getAuthority().equals("ROLE_" + role.name())) {
                        roles.add(role);
                    }
                }
            }
            boolean secretary = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_SECRETARY"));
            if (roles.isEmpty() && !(allowSecretary && secretary)) {
                throw ChatException.forbidden();
            }
            return new ChatActor(id, Set.copyOf(roles));
        } catch (IllegalArgumentException e) {
            throw ChatException.forbidden();
        }
    }

    public void require(ParticipantRole role) {
        if (!roles.contains(role)) {
            throw ChatException.forbidden();
        }
    }
}
