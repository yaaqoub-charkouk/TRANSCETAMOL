package trancetamol.registration.service;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
// import org.keycloak.admin.client.Keycloak;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

// import trancetamol.registration.config.KeycloakAdminProperties;
import trancetamol.registration.dto.KeycloakFormDto;
import com.fasterxml.jackson.annotation.JsonProperty;

record TokenResponse(

    @JsonProperty("access_token")
    String accessToken

) {}


@Component
public class KeycloakAdminService {

    public KeycloakAdminService(){
    }

    public String createUser(KeycloakFormDto keycloakFormDto){

        // first creating a body for auth the service
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();

        body.add("grant_type", "client_credentials");
        body.add("client_id", "registration-service");
        body.add("client_secret", "registration-secret");
        //---------

        // second building a client to ask for a token in order to auth the service 
        RestClient restClient =  RestClient.builder().build();
        //sending an http request
        TokenResponse token = restClient
        .post()
        .uri("http://keycloak:9090/realms/ft_trancetamol/protocol/openid-connect/token")
        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
        .body(body)
        .retrieve()
        .body(TokenResponse.class);

        return restClient.post()
        .uri("http://keycloak:9090/admin/realms/ft_trancetamol/users")
        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
        .body(keycloakFormDto)
        .retrieve()
        .body(String.class);
    }
}
