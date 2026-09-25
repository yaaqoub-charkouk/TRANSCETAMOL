package com.transcetamol.doctorverificationservice.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.transcetamol.doctorverificationservice.config.ServiceIntegrationProperties;
import com.transcetamol.doctorverificationservice.exception.DependencyUnavailableException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;

@Component
public class FileServiceTokenProvider {
    private final RestClient client;
    private final ServiceIntegrationProperties properties;
    private String cachedToken;
    private Instant renewAt = Instant.EPOCH;

    public FileServiceTokenProvider(@Qualifier("fileTokenRestClient") RestClient client,
                                    ServiceIntegrationProperties properties) {
        this.client = client;
        this.properties = properties;
    }

    public synchronized String accessToken() {
        if (cachedToken != null && Instant.now().isBefore(renewAt)) {
            return cachedToken;
        }
        if (properties.getFileClientSecret().isBlank() || properties.getFileClientId().isBlank()
                || properties.getFileTokenUri().isBlank()) {
            throw new DependencyUnavailableException("File Service OAuth2 credentials are not configured");
        }
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", properties.getFileClientId());
        form.add("client_secret", properties.getFileClientSecret());
        Instant requestedAt = Instant.now();
        try {
            TokenResponse response = client.post().uri(properties.getFileTokenUri())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form)
                    .retrieve().body(TokenResponse.class);
            if (response == null || response.accessToken() == null || response.accessToken().isBlank()
                    || !"Bearer".equalsIgnoreCase(response.tokenType()) || response.expiresIn() <= 0) {
                throw new DependencyUnavailableException("Keycloak returned an invalid File Service token response");
            }
            cachedToken = response.accessToken();
            renewAt = requestedAt.plusSeconds(Math.max(0, response.expiresIn() - 30));
            return cachedToken;
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("Could not obtain a File Service access token");
        }
    }

    record TokenResponse(@JsonProperty("access_token") String accessToken,
                         @JsonProperty("token_type") String tokenType,
                         @JsonProperty("expires_in") long expiresIn) {}
}
