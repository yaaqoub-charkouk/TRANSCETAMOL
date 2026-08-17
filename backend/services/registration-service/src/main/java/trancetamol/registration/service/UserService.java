package trancetamol.registration.service;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.annotation.JsonProperty;

import trancetamol.registration.config.KeycloakAdminProperties;

record TokenResponse(

    @JsonProperty("access_token")
    String accessToken

) {}

record keycloakUserResponse(
    String id,
    boolean emailVerified
) {
}
@Component
public class UserService {
    
    private final KeycloakAdminProperties keycloakAdminProperties;
    UserService(KeycloakAdminProperties keycloakAdminProperties){
        this.keycloakAdminProperties = keycloakAdminProperties;
    }


    private ResponseEntity<Object> handleError(RestClientResponseException e){

        HttpStatusCode statusCode = e.getStatusCode();
        if (statusCode.value() == 400 || statusCode.value() == 409){
            return ResponseEntity.status(statusCode.value())
                                 .body(Map.of("success", false,
                                              "message", e.getResponseBodyAsString()
            ));
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false,
                                                                     "message", "Registration service failed"));
    }

    public ResponseEntity<Object> handleEmailVerificationState(String userId){

        MultiValueMap<String, String> clientCredentials = new LinkedMultiValueMap<>();
        clientCredentials.add("grant_type", "client_credentials");
        clientCredentials.add("client_id", keycloakAdminProperties.clientId());
        clientCredentials.add("client_secret", keycloakAdminProperties.clientSecret());



        RestClient restClient = RestClient.builder().build();
        TokenResponse token = null;

        try {
            token = restClient
            .post()
            .uri("http://keycloak:9090/realms/ft_transcetamol/protocol/openid-connect/token")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .retrieve()
            .body(TokenResponse.class);
        } catch (RestClientResponseException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false,
                                                                     "message", "Registration service failed"));
        }

        // retrieve user info from keycloak
            keycloakUserResponse user = null;
            try {
                user = restClient.get()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{user-id}",userId)
                .header(HttpHeaders.AUTHORIZATION,"Bearer " + token.accessToken())
                .retrieve()
                .body(keycloakUserResponse.class);
            } catch (RestClientResponseException e) {
               return handleError(e);
            }
            if (!user.emailVerified()){
                return ResponseEntity.status(HttpStatus.OK).body(Map.of("success", true,
                                                                        "message", "email not verified",
                                                                        "userId", userId));
            }
            // informing user service that email has been verified
            try {
                restClient.put()
                .uri("http://user-service:8082/internal/users/{id}/email-verification", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
                .body(user)
                .retrieve()
                .toBodilessEntity();
            } catch (RestClientResponseException e) {
                return handleError(e);
            }
        return ResponseEntity.status(HttpStatus.OK).body(Map.of("success", true,
                                                                        "message", "email verified successfully",
                                                                        "userId", userId));
    }


}
