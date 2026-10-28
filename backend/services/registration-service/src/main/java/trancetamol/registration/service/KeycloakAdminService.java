package trancetamol.registration.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import tools.jackson.databind.json.JsonMapper;
import trancetamol.registration.config.KeycloakAdminProperties;
import trancetamol.registration.dto.*;
import trancetamol.registration.form.RegistrationForm;
import trancetamol.registration.mapper.UserServiceMapper;


@Service 
public class KeycloakAdminService {

    @Value("${app.frontend-url:http://localhost:5173/}")
    private String frontendUrl;

    private final KeycloakAdminProperties       keycloakAdminProperties;
    private final UserServiceMapper             userServiceMapper;
    private final MultiValueMap<String, String> clientCredentials;
    private final RestClient                    restClient;

    public                        KeycloakAdminService(KeycloakAdminProperties keycloakAdminProperties, UserServiceMapper userServiceMapper){
        this.keycloakAdminProperties = keycloakAdminProperties;
        this.userServiceMapper = userServiceMapper;
        clientCredentials = new LinkedMultiValueMap<>();

        clientCredentials.add("grant_type", "client_credentials");
        clientCredentials.add("client_id", keycloakAdminProperties.clientId());
        clientCredentials.add("client_secret", keycloakAdminProperties.clientSecret());

        restClient = RestClient.builder().build();
    }

    private ServiceToken          getServiceToken(){
        ServiceToken token;
        try{
            token = restClient
                    .post()
                    .uri("http://keycloak:9090/realms/ft_transcetamol/protocol/openid-connect/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(clientCredentials)
                    .retrieve()
                    .body(ServiceToken.class);

        }catch(RestClientResponseException e){

            throw new RestClientResponseException("Registration service failed", 500, "Internal server error", null, null, null);
        }
        return token;
    }
    
    public ResponseEntity<Object> createUser(KeycloakFormDto keycloakFormDto, RegistrationForm registrationForm){

        //getting a token for authenticating the service
        ServiceToken token = getServiceToken();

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
        SetPasswordDto passRecord = new SetPasswordDto("password", registrationForm.getPassword(), false);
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

        //getting a token for authenticating the service
        ServiceToken token = getServiceToken();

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
                .queryParam("redirect_uri", frontendUrl)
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

        ServiceToken token = getServiceToken();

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

       Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
       String userId = null;
       if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt){
            userId = jwt.getSubject();
       }

       ServiceToken serviceToken = getServiceToken();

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


       ServiceToken serviceToken = getServiceToken();

       restClient
               .delete()
               .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{userId}", userId)
               .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
               .retrieve()
               .toBodilessEntity();


       return ResponseEntity.status(HttpStatus.NO_CONTENT).body(Map.of(
               "success", true,
               "message", "user has been deleted successfully",
               "userid", userId));
   }

   public ResponseEntity<Object> updateUserInfo(String userId, UpdateInfoDto updateInfoDto){

       ServiceToken serviceToken = getServiceToken();

        KeycloakFormDto user = restClient
                .get()
                .uri("http://keycloak:9090/admin/realms/{realm}/users/{user-id}", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                .retrieve()
                .body(KeycloakFormDto.class);


        if (user == null)
            throw new RestClientResponseException("Registration service failed", 500, "Internal server error", null, null, null);

        if (updateInfoDto.firstName() != null){
            user.setFirstName(updateInfoDto.firstName());
        }

        if (updateInfoDto.lastName() != null){
            user.setLastName(updateInfoDto.lastName());
        }

        if (updateInfoDto.email() != null){
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>(clientCredentials);
            body.set("grant_type", "password");
            body.add("username", updateInfoDto.userName());
            body.add("password", updateInfoDto.password());

            restClient.post()
                    .uri(
                            uriBuilder -> uriBuilder.scheme("http")
                                    .host("keycloak")
                                    .port(9090)
                                    .path("/realms/ft_transcetamol/protocol/openid-connect/token").build()
                    )
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
            user.setEmail(updateInfoDto.email());
            user.setEmailVerified(false);
        }

       restClient
               .put()
               .uri("http://keycloak:9090/admin/realms/{realm}/users/{user-id}", userId)
               .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
               .contentType(MediaType.APPLICATION_JSON)
               .body(user)
               .retrieve()
               .toBodilessEntity();
        if (updateInfoDto.email() != null){
            restClient.put()
                    .uri(
                uriBuilder -> uriBuilder
                        .scheme("http")
                        .host("keycloak")
                        .port(9090)
                        .path("/admin/realms/ft_transcetamol/users/{user-id}/send-verify-email")
                        .queryParam("client_id", keycloakAdminProperties.clientId())
                        .queryParam("redirect_uri", frontendUrl)
                        .build(userId)
                    )
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                    .retrieve()
                    .toBodilessEntity();
        }

        return ResponseEntity.status(HttpStatus.OK).body(Map.of(
                "success", true,
                "message", "user info has been updated successfully",
                "userId", userId));
   }

   public ResponseEntity<Object> updateDoctorRole(String userId){

   ServiceToken serviceToken = getServiceToken();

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

   public ResponseEntity<Object> updatePassword(String userId, UpdatePasswordDto updatePasswordDto){

        if (updatePasswordDto.currentPassword().equals(updatePasswordDto.newPassword())){
            throw new RestClientResponseException("Current password and new password are equal", 400,
                    "null", null, null, null);
        }
        if (!updatePasswordDto.confirmation().equals(updatePasswordDto.newPassword())){
           throw new RestClientResponseException("New password and confirmPassword are not equal", 400,
                   "null", null, null, null);
       }

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>(clientCredentials);
        body.set("grant_type", "password");
        body.add("username", updatePasswordDto.userName());
        body.add("password", updatePasswordDto.currentPassword());

       restClient.post()
               .uri(
                       uriBuilder -> uriBuilder.scheme("http")
                               .host("keycloak")
                               .port(9090)
                               .path("/realms/ft_transcetamol/protocol/openid-connect/token").build()
               )
               .contentType(MediaType.APPLICATION_FORM_URLENCODED)
               .body(body)
               .retrieve()
               .toBodilessEntity();
       ServiceToken serviceToken = getServiceToken();
       // setting the password
       SetPasswordDto passRecord = new SetPasswordDto("password", updatePasswordDto.newPassword(), false);
       try{
           restClient.put()
                   .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/" + userId + "/reset-password")
                   .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                   .contentType(MediaType.APPLICATION_JSON)
                   .body(passRecord)
                   .retrieve()
                   .toBodilessEntity();
       }
       catch(RestClientResponseException e)
       {
           throw new RestClientResponseException("Registration service failed", 500, "Internal server error", null, null, null);

       }
    return ResponseEntity.status(HttpStatus.OK).body(Map.of("message", "password has been changed successfully"));
   }

}

//ADTODO: THE RIGHT STATUS CODE SHOULD BE RETURNED 200, 201...
//ADTODO: WHAT IS AN (EVERY CONCEPT)


