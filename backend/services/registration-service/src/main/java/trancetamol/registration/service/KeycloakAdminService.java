package trancetamol.registration.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.*;
import org.springframework.jmx.export.metadata.ManagedOperation;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.annotation.JsonProperty;

import trancetamol.registration.config.KeycloakAdminProperties;
import trancetamol.registration.dto.KeycloakFormDto;
import trancetamol.registration.form.RegistrationForm;
import trancetamol.registration.mapper.UserServiceMapper;

import javax.print.attribute.standard.Media;


record keycloakUserResponse(
    String id,
    boolean emailVerified
) {
}

record ServiceToken(

    @JsonProperty("access_token")
    String accessToken

) {}
record Password_record(

    String type,
    String value,
    boolean temporary

) {}

record RealmRole(String id, String name){
    
}

record RequiredAction(List<String> requiredActions){}


@Service 
public class KeycloakAdminService {

    private final KeycloakAdminProperties keycloakAdminProperties;
    private final UserServiceMapper userServiceMapper;

    public KeycloakAdminService(KeycloakAdminProperties keycloakAdminProperties, UserServiceMapper userServiceMapper){
        this.keycloakAdminProperties = keycloakAdminProperties;
        this.userServiceMapper = userServiceMapper;
    }
    
    public ResponseEntity<Object> createUser(KeycloakFormDto keycloakFormDto, RegistrationForm registrationForm){

        // first creating a body for authenticating the client(not the user)
        MultiValueMap<String, String> client_credentials = new LinkedMultiValueMap<>();

        client_credentials.add("grant_type", "client_credentials");
        client_credentials.add("client_id", keycloakAdminProperties.clientId());
        client_credentials.add("client_secret", keycloakAdminProperties.clientSecret());
        //---------

        // second is building a client to ask for a token in order to authenticate the client 
        RestClient restClient =  RestClient.builder().build();

        //getting a token for authenticating the service
        ServiceToken token;
        try{
            token = restClient
            .post()
            .uri("http://keycloak:9090/realms/ft_transcetamol/protocol/openid-connect/token")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(client_credentials)
            .retrieve()
            .body(ServiceToken.class);

        }catch(RestClientResponseException e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", "Registration service failed"));
        }
        //Creating the user
        ResponseEntity<Void>   userCreationRes = restClient.post()
            .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
            .contentType(MediaType.APPLICATION_JSON)
            .body(keycloakFormDto)
            .retrieve()
            .toBodilessEntity();
        

        String location = userCreationRes.getHeaders().getLocation().toString();
        String userId = location.substring(location.lastIndexOf("/") + 1);

        // setting the password
        Password_record passRecord = new Password_record("password", registrationForm.getPassword(), false);
        try{
                restClient.put()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/" + userId + "/reset-password")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(passRecord)
                .retrieve()
                .toBodilessEntity();
        }
        catch(RestClientResponseException e)
        {
            try{
                restClient.delete()
                        .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/" + userId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
                        .retrieve()
                        .toBodilessEntity();
            }catch(RestClientResponseException de){
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();

            }
            throw e;
        }

        // getting role realm
        RealmRole realmRole;
        try{
            realmRole = restClient.get()
            .uri("http://keycloak:9090/admin/realms/ft_transcetamol/roles/" + registrationForm.getRole())
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
            .retrieve()
            .body(RealmRole.class);            
        }
        catch(RestClientResponseException e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false,
                                                                                        "message", "Registration service failed"));
        }

        // assigning the role to the user
        try {
            restClient.post()
            .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/" + userId + "/role-mappings/realm")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
            .contentType(MediaType.APPLICATION_JSON)
            .body(List.of(realmRole))
            .retrieve()
            .toBodilessEntity();
        } catch (RestClientResponseException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success",false, "message", "Registration service failed to assign role"));
        }

        // send user info to user service
        restClient.post()
        .uri("http://user-service:8082/internal/users")
        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
        .body(userServiceMapper.toDto(registrationForm, userId))
        .retrieve()
        .toBodilessEntity();


        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success", true,
                                                                        "message", "User created successfully",
                                                                        "userId", userId));
    }

    public ResponseEntity<Object> sendVerificationLink(String userId){
         // first creating a body for authenticating the client(not the user)
        MultiValueMap<String, String> client_credentials = new LinkedMultiValueMap<>();

        client_credentials.add("grant_type", "client_credentials");
        client_credentials.add("client_id", keycloakAdminProperties.clientId());
        client_credentials.add("client_secret", keycloakAdminProperties.clientSecret());
        //---------

        // second is building a client to ask for a token in order to authenticate the client 
        RestClient restClient =  RestClient.builder().build();

        //getting a token for authenticating the service
        ServiceToken token = null;
        try{
            token = restClient
            .post()
            .uri("http://keycloak:9090/realms/ft_transcetamol/protocol/openid-connect/token")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(client_credentials)
            .retrieve()
            .body(ServiceToken.class);
            
        }catch(RestClientResponseException e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("success", false, "message", "Registration service failed"));
        }

        // send email verification 
        try {
            restClient.put()
            .uri(
                uriBuilder -> uriBuilder
                .scheme("http")
                .host("keycloak")
                .port(9090)
                .path("/admin/realms/ft_transcetamol/users/{user-id}/send-verify-email")
                .queryParam("client_id", keycloakAdminProperties.clientId())
                .queryParam("redirect_uri", "http://localhost:5173/")
                .build(userId)
            )
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
            .retrieve()
            .toBodilessEntity();
        } catch (RestClientResponseException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success",false, "message", e.getMessage()));
        }

        return ResponseEntity.status(HttpStatus.OK).body(Map.of("success", true,
                                                                        "message", "Email verification link has been sent",
                                                                        "userId", userId));
    }

    public ResponseEntity<Object> checkEmailVerificationState(String userId){

        MultiValueMap<String, String> clientCredentials = new LinkedMultiValueMap<>();
        clientCredentials.add("grant_type", "client_credentials");
        clientCredentials.add("client_id", keycloakAdminProperties.clientId());
        clientCredentials.add("client_secret", keycloakAdminProperties.clientSecret());



        RestClient restClient = RestClient.builder().build();
        ServiceToken token = null;

        try {
            token = restClient
            .post()
            .uri("http://keycloak:9090/realms/ft_transcetamol/protocol/openid-connect/token")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(clientCredentials)
            .retrieve()
            .body(ServiceToken.class);
        } catch (RestClientResponseException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false,
                                                                     "message", "Registration service failed"));
        }

        // retrieve user info from keycloak
            keycloakUserResponse user = restClient
                .get()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{user-id}",userId)
                .header(HttpHeaders.AUTHORIZATION,"Bearer " + token.accessToken())
                .retrieve()
                .body(keycloakUserResponse.class);
            if (!user.emailVerified()){
                return ResponseEntity.status(HttpStatus.OK).body(Map.of("success", true,
                                                                        "message", "email not verified",
                                                                        "userId", userId));
            }
        return ResponseEntity.status(HttpStatus.OK).body(Map.of("success", true,
                                                                        "message", "email has been verified successfully",
                                                                        "userId", userId));
    }

   public ResponseEntity<Object> enable2fa(){

       MultiValueMap<String, String> credentials = new LinkedMultiValueMap<>();

       credentials.add("grant_type", "client_credentials");
       credentials.add("client_id", keycloakAdminProperties.clientId());
       credentials.add("client_secret", keycloakAdminProperties.clientSecret());

       Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
       String userId = null;
       if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt){
            userId = jwt.getSubject();
       }


       RestClient restClient = RestClient.builder().build();
       ServiceToken serviceToken = restClient
        .post()
        .uri("http://keycloak:9090/realms/ft_transcetamol/protocol/openid-connect/token")
        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
        .body(credentials)
        .retrieve()
        .body(ServiceToken.class);

       RequiredAction requiredActions = restClient.get()
           .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{user-id}", userId)
           .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
           .retrieve()
           .body(RequiredAction.class);
       
       
       List<String> action = requiredActions.requiredActions() == null ? 
                    new ArrayList<>() : 
                    new ArrayList<>(requiredActions.requiredActions());
    
       if(!action.contains("CONFIGURE_TOTP"))
            action.add("CONFIGURE_TOTP");


           restClient
           .put()
           .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{user-id}", userId)
           .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
           .body(new RequiredAction(action))
           .retrieve()
           .body(Object.class);

       return ResponseEntity.status(HttpStatus.OK).body(Map.of("success", true,
                                                                "message", "2FA configured successfully",
                                                                 "userId", userId));
   }

   public ResponseEntity<Object> deleteUser(String userId) {

       MultiValueMap<String, String> credentials = new LinkedMultiValueMap<>();

       credentials.add("grant_type", "client_credentials");
       credentials.add("client_id", keycloakAdminProperties.clientId());
       credentials.add("client_secret", keycloakAdminProperties.clientSecret());

       RestClient restClient = RestClient.builder().build();


       ServiceToken serviceToken = restClient
               .post()
               .uri(uriBuilder -> uriBuilder
                       .scheme("http")
                       .path("keycloak:9090/admin/realms/ft_transcetamol/protocol/openid_connect/token")
                       .build())
               .contentType(MediaType.APPLICATION_FORM_URLENCODED)
               .body(credentials)
               .retrieve()
               .body(ServiceToken.class);

       try {
           restClient
                   .delete()
                   .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{userId}", userId)
                   .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                   .retrieve()
                   .toBodilessEntity();
       }
       catch (RestClientResponseException e){
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                   "success", false,
                   "message", "failed to delete user",
                   "userId", userId));
       }

       return ResponseEntity.status(HttpStatus.NO_CONTENT).body(Map.of(
               "success", true,
               "message", "user has been deleted successfully",
               "userid", userId));
   }


    //ADTODO: THE RIGHT STATUS CODE SHOULD BE RETURNED 200, 201...
   public ResponseEntity<Object> updateDoctorRole(String userId){

    MultiValueMap<String, String> credentials = new LinkedMultiValueMap<>();

    credentials.add("grant_type", "client_credentials");
    credentials.add("client_id", keycloakAdminProperties.clientId());
    credentials.add("client_secret", keycloakAdminProperties.clientSecret());

    RestClient restClient = RestClient.builder().build();//ADTODO: make RestClient the bean.

    ServiceToken serviceToken = restClient
        .post()
        .uri("http://keycloak:9090/realms/ft_transcetamol/protocol/openid-connect/token")
        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
        .body(credentials)
        .retrieve()
        .body(ServiceToken.class);

    //get the old Role (DOCTOR_APPLICANT)
    RealmRole oldRole = restClient
                .get()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/roles/{roleName}", "DOCTOR_APPLICANT")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                .retrieve()
                .body(RealmRole.class);

    //remove the old Role from the user roles
    restClient.method(HttpMethod.DELETE)
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{userId}/role-mappings/realm", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(oldRole))
                .retrieve()
                .toBodilessEntity();


    //get the new role DOCTOR
    RealmRole newRole = restClient
                .get()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/roles/{roleName}", "DOCTOR")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                .retrieve()
                .body(RealmRole.class);

    restClient
                .post()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{userId}/role-mappings/realm", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(newRole))
                .retrieve()
                .toBodilessEntity();

    return ResponseEntity.status(HttpStatus.OK).body(Map.of("success", true,
            "message", "the DOCTOR_APPLICANT role has been updated to DOCTOR successfully",
            "userId", userId));
   }
}


