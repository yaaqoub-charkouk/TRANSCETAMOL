
package trancetamol.appointment.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
public class KeycloakServiceTokenClient {

    private final RestClient restClient;
    private final String clientId;
    private final String clientSecret;

    public KeycloakServiceTokenClient(
            @Value("${care-access.keycloak-url}") String keycloakUrl,
            @Value("${care-access.realm}") String realm,
            @Value("${care-access.client-id}") String clientId,
            @Value("${care-access.client-secret}") String clientSecret
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(keycloakUrl)
                .build();

        this.tokenPath =
                "/realms/" + realm + "/protocol/openid-connect/token";

        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    private final String tokenPath;

    private record TokenResponse(
            @JsonProperty("access_token") String accessToken
    ) {}

    public String getAccessToken() {
        MultiValueMap<String, String> body =
                new LinkedMultiValueMap<>();

        body.add("grant_type", "client_credentials");
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);

        TokenResponse response = restClient.post()
                .uri(tokenPath)
                .contentType(
                        MediaType.APPLICATION_FORM_URLENCODED
                )
                .body(body)
                .retrieve()
                .body(TokenResponse.class);

        if (response == null
                || response.accessToken() == null
                || response.accessToken().isBlank()) {
            throw new IllegalStateException(
                    "Keycloak returned an empty service token"
            );
        }

        return response.accessToken();
    }
}
