package com.transcetamol.communicationservice.client;

import com.transcetamol.communicationservice.config.ChatProperties;
import com.transcetamol.communicationservice.exception.ChatException;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Component
public class UserServiceClient {
    private final RestClient client;

    public UserServiceClient(ChatProperties properties) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(properties.getConnectTimeout());
        factory.setReadTimeout(properties.getReadTimeout());
        var builder = RestClient.builder().baseUrl(properties.getUserServiceUri()).requestFactory(factory);
        if (!properties.getUserServiceToken().isBlank()) {
            builder.defaultHeader("Authorization", "Bearer " + properties.getUserServiceToken());
        }
        client = builder.build();
    }

    public boolean doctorExists(UUID id) {
        return get("/internal/doctors/exists/{id}", id);
    }

    public boolean patientExists(UUID id) {
        return get("/internal/patients/exists/{id}", id);
    }

    public void requireActive(UUID doctorId, UUID patientId) {
        if (!get("/internal/doctors/{doctorId}/patients/{patientId}/active", doctorId, patientId)) {
            throw ChatException.forbidden();
        }
    }

    public void requireChatAllowed(UUID doctorId, UUID patientId) {
        if (!get("/internal/doctors/{doctorId}/patients/{patientId}/chat-allowed", doctorId, patientId)) {
            throw ChatException.forbidden();
        }
    }

    public void requireAcceptedFriends(java.util.List<UUID> targets, String token) {
        try {
            Boolean accepted = client.get().uri(builder -> builder.path("/internal/friendships/me/accepted")
                    .queryParam("userIds", targets.stream().map(UUID::toString).collect(java.util.stream.Collectors.joining(","))).build())
                    .headers(headers -> headers.setBearerAuth(token)).retrieve().body(Boolean.class);
            if (accepted == null) throw ChatException.unavailable("User Service");
            if (!accepted) throw ChatException.forbidden();
        } catch (org.springframework.web.client.HttpClientErrorException failure) {
            if (failure.getStatusCode().value() == 401 || failure.getStatusCode().value() == 403)
                throw ChatException.forbidden();
            throw ChatException.unavailable("User Service");
        } catch (RestClientException failure) {
            throw ChatException.unavailable("User Service");
        }
    }

    private boolean get(String path, Object... args) {
        try {
            Boolean result = client.get().uri(path, args).retrieve().body(Boolean.class);
            // An empty or failed response is not permission to send a message.
            if (result == null) {
                throw ChatException.unavailable("User Service");
            }
            return result;
        } catch (RestClientException e) {
            throw ChatException.unavailable("User Service");
        }
    }
}
