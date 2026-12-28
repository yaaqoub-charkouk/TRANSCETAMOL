package com.transcetamol.communicationservice.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.transcetamol.communicationservice.config.ChatProperties;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import java.time.Instant;
import java.util.*;

@Component
public class PresenceFriendClient {
    private record Token(@JsonProperty("access_token") String accessToken, @JsonProperty("expires_in") long expiresIn) {}
    private final RestClient http;
    private final ChatProperties properties;
    private String accessToken;
    private Instant renewAt = Instant.EPOCH;

    public PresenceFriendClient(ChatProperties properties) {
        this.properties = properties;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(properties.getConnectTimeout());
        factory.setReadTimeout(properties.getReadTimeout());
        this.http = RestClient.builder().requestFactory(factory).build();
    }

    public List<UUID> accepted(UUID id, String role) {
        var result = http.get().uri(properties.getUserServiceUri() + "/internal/friendships/users/{id}/accepted?role={role}", id, role)
                .headers(h -> h.setBearerAuth(token())).retrieve().body(UUID[].class);
        return result == null ? List.of() : Arrays.asList(result);
    }

    private synchronized String token() {
        if (accessToken != null && Instant.now().isBefore(renewAt)) return accessToken;
        if (properties.getPresenceClientSecret().isBlank()) throw new IllegalStateException("Presence client secret is missing");
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", properties.getPresenceClientId());
        form.add("client_secret", properties.getPresenceClientSecret());
        Token result = http.post().uri(properties.getPresenceTokenUri()).contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form).retrieve().body(Token.class);
        if (result == null || result.accessToken() == null) throw new IllegalStateException("Presence token unavailable");
        accessToken = result.accessToken();
        renewAt = Instant.now().plusSeconds(Math.max(0, result.expiresIn() - 30));
        return accessToken;
    }
}
