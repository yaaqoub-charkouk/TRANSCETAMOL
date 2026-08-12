package trancetamol.registration.service;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
// import org.keycloak.admin.client.Keycloak;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

// import trancetamol.registration.config.KeycloakAdminProperties;
import trancetamol.registration.dto.KeycloakFormDto;
import com.fasterxml.jackson.annotation.JsonProperty;

record TokenResponse(

    @JsonProperty("access_token")
    String accessToken

) {}
record Password_record(

    String type,
    String value,
    boolean temporary

) {}


@Component
public class KeycloakAdminService {

    public String createUser(KeycloakFormDto keycloakFormDto, String password){

        // first creating a body for authenticating the client(not the user)
        MultiValueMap<String, String> client_credentials = new LinkedMultiValueMap<>();

        client_credentials.add("grant_type", "client_credentials");
        client_credentials.add("client_id", "registration-service");
        client_credentials.add("client_secret", "registration-secret");
        //---------

        // second is building a client to ask for a token in order to authenticate the client 
        RestClient restClient =  RestClient.builder().build();

        //sending an http request
        ResponseEntity<Void> res = null;
        try{
            TokenResponse token = restClient
            .post()
            .uri("http://keycloak:9090/realms/ft_trancetamol/protocol/openid-connect/token")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(client_credentials)
            .retrieve()
            .body(TokenResponse.class);
    
            res = restClient.post()
            .uri("http://keycloak:9090/admin/realms/ft_trancetamol/users")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
            .body(keycloakFormDto)
            .retrieve()
            .toBodilessEntity();

            String location = res.getHeaders().getLocation().toString();
            String userId = location.substring(location.lastIndexOf("/") + 1);

            Password_record passRecrd = new Password_record("password", password, false);
            ResponseEntity<Void> res2 = restClient.put()
                .uri("http://keycloak:9090/admin/realms/ft_trancetamol/users/" + userId + "/reset-password")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
                .body(passRecrd)
                .retrieve()
                .toBodilessEntity();
            
        }catch(RestClientResponseException e){
            System.out.println(e.getMessage());
        }
        catch(Exception e){
            System.out.println(e.getMessage());
        }

        return res.toString();
    }
}
