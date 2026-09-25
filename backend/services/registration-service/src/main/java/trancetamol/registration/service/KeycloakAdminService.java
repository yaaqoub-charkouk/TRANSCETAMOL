package trancetamol.registration.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.*;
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
        ServiceToken token = null;
        ResponseEntity<Void> userCreationRes = null;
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
        try{
            userCreationRes = restClient.post()
            .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
            .contentType(MediaType.APPLICATION_JSON)
            .body(keycloakFormDto)
            .retrieve()
            .toBodilessEntity();
        }catch(RestClientResponseException e){
            return handleError(e);
        }
        

        String location = userCreationRes.getHeaders().getLocation().toString();
        String userId = location.substring(location.lastIndexOf("/") + 1);

        // setting the password
        Password_record passRecrd = new Password_record("password", registrationForm.getPassword(), false);
        try{
                restClient.put()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/" + userId + "/reset-password")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(passRecrd)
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
            return handleError(e);
        }

        // getting role realm
        RealmRole realmRole = null;
        try{
            realmRole = restClient.get()
            .uri("http://keycloak:9090/admin/realms/ft_transcetamol/roles/" + registrationForm.getRole())
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
            .retrieve()
            .body(RealmRole.class);            
        }
        catch(RestClientResponseException e){
            System.out.println(e.getMessage());
            System.out.println(e.getResponseBodyAsString());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false,
                                                                                        "message", "Registration service failed3"));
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
        try {
            restClient.post()
            .uri("http://user-service:8082/internal/users")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
            .body(userServiceMapper.toDto(registrationForm, userId))
            .retrieve()
            .toBodilessEntity();
        } catch (RestClientResponseException e) {
            return handleError(e);
        }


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
            System.out.println(e.getMessage());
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
            // // informing user service that email has been verified
            // try {
            //     restClient.put()
            //     .uri("http://user-service:8082/internal/users/{id}/email-verification", userId)
            //     .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
            //     .body(user)
            //     .retrieve()
            //     .toBodilessEntity();
            // } catch (RestClientResponseException e) {
            //     return handleError(e);
            // }
        return ResponseEntity.status(HttpStatus.OK).body(Map.of("success", true,
                                                                        "message", "email verified successfully",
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
       ServiceToken serviceToken = null;
       try {
            serviceToken = restClient
        .post()
        .uri("http://keycloak:9090/realms/ft_transcetamol/protocol/openid-connect/token")
        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
        .body(credentials)
        .retrieve()
        .body(ServiceToken.class);
       } catch (RestClientResponseException e) {
            return handleError(e);
       }

       RequiredAction requiredActions = null;
       try {
            requiredActions = restClient.get()
           .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{user-id}", userId)
           .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
           .retrieve()
           .body(RequiredAction.class);
       } catch (RestClientResponseException e) {
            return handleError(e);
       }
       
       
       List<String> action = requiredActions.requiredActions() == null ? 
                    new ArrayList<>() : 
                    new ArrayList<>(requiredActions.requiredActions());
    
       if(!action.contains("CONFIGURE_TOTP"))
            action.add("CONFIGURE_TOTP");


       try {
           restClient
           .put()
           .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{user-id}", userId)
           .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
           .body(new RequiredAction(action))
           .retrieve()
           .body(Object.class);
       } catch (RestClientResponseException e) {
            return handleError(e);
       }

       return ResponseEntity.status(HttpStatus.OK).body(Map.of("success", true,
                                                                "message", "2FA configured successfully",
                                                                 "userId", userId));
   }

   //ADTODO: DELETE USER ENDPOINT

    //ADTODO: THE RIGHT STATUS CODE SHOULD BE RETURNED 200, 201...
   public ResponseEntity<Object> updateDoctorRole(String userId){

    MultiValueMap<String, String> credentials = new LinkedMultiValueMap<>();

    credentials.add("grant_type", "client_credentials");
    credentials.add("client_id", keycloakAdminProperties.clientId());
    credentials.add("client_secret", keycloakAdminProperties.clientSecret());

    RestClient restClient = RestClient.builder().build();

    ServiceToken serviceToken = null;
    try {
        serviceToken = restClient
        .post()
        .uri("http://keycloak:9090/realms/ft_transcetamol/protocol/openid-connect/token")
        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
        .body(credentials)
        .retrieve()
        .body(ServiceToken.class);

    } catch (RestClientResponseException e) {
        return handleError(e);
    }


    //get the old Role (DOCTOR_APPLICANT)
    RealmRole oldRole;
    try { //ADTODO: USE THE GLOBAL EXCEPTION HANDLER
        oldRole = restClient
                .get()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/roles/{roleName}", "DOCTOR_APPLICANT")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                .retrieve()
                .body(RealmRole.class);

    }catch (RestClientResponseException e){
        return handleError(e);
    }

    //remove it from the user roles
    try {
        restClient.method(HttpMethod.DELETE)//ADTODO: WHY HttpMethod.DELETE NOT .delete
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{userId}/role-mappings/realm", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(oldRole))
                .retrieve()
                .toBodilessEntity();
    }catch (RestClientResponseException e){
        return handleError(e);
    }


    //get the new role DOCTOR
    RealmRole newRole;//ADTODO: MAKE IT BEAN OR WHATEVER

    try {
        newRole = restClient
                .get()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/roles/{roleName}", "DOCTOR")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                .retrieve()
                .body(RealmRole.class);


    }catch(RestClientResponseException e){
        return handleError(e);
    }


    try {
        restClient
                .post()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamole/users/{userId}/roles-mappings/realm", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(newRole))
                .retrieve()
                .toBodilessEntity();
    }catch (RestClientResponseException e){
        return handleError(e);
    }



    return ResponseEntity.status(HttpStatus.OK).body(Map.of("success", true,
            "message", "the DOCTOR_APPLICANT role has been updated successfully",
            "userId", userId));
   }
}


