package trancetamol.registration.service;

import java.util.*;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;
import trancetamol.registration.config.KeycloakAdminProperties;
import trancetamol.registration.dto.*;
import trancetamol.registration.form.RegistrationForm;
import trancetamol.registration.mapper.UserServiceMapper;


@Service 
public class KeycloakAdminService {

    private final KeycloakAdminProperties       keycloakAdminProperties;
    private final UserServiceMapper             userServiceMapper;
    private final MultiValueMap<String, String> clientCredentials;
    private final RestClient                    restClient;

    public  KeycloakAdminService(KeycloakAdminProperties keycloakAdminProperties, UserServiceMapper userServiceMapper){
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
    private String                getCurrentUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null &&
                authentication.getPrincipal() instanceof Jwt jwt) {

            return jwt.getSubject();
        }

        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "User not authenticated"
        );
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

//                         |||
//    ADTODO: RE AUTH HERE VVV
    public ResponseEntity<Object> enable2fa(){

       String userId = getCurrentUserId();

       ServiceToken serviceToken = getServiceToken();

       RequiredAction requiredActions = restClient.get()
           .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{user-id}", userId)
           .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
           .retrieve()
           .body(RequiredAction.class);

       if (requiredActions == null) {
           throw new IllegalStateException("Keycloak user not found");
       }


       List<String> action = requiredActions.requiredActions() == null ? 
                    new ArrayList<>() : 
                    new ArrayList<>(requiredActions.requiredActions());
    
       if(!action.contains("CONFIGURE_TOTP")) {
           action.add("CONFIGURE_TOTP");
           restClient
                   .put()
                   .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{user-id}", userId)
                   .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                   .body(new RequiredAction(action))
                   .retrieve()
                   .body(Object.class);
       }
       return ResponseEntity.status(HttpStatus.OK).body(Map.of("success", true,
                                                                "message", "2FA setup requested successfully",
                                                                 "userId", userId));
   }

    public ResponseEntity<Object> check2faState() {

        String userId = getCurrentUserId();
        ServiceToken serviceToken = getServiceToken();

        List<KeycloakCredential> credentials = restClient.get()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{userId}/credentials",
                        userId)
                .header(HttpHeaders.AUTHORIZATION,
                        "Bearer " + serviceToken.accessToken())
                .retrieve()
                .body(new ParameterizedTypeReference<List<KeycloakCredential>>() {});

        boolean enabled = credentials != null &&
                credentials.stream()
                        .anyMatch(c -> "otp".equals(c.type()));

        RequiredAction requiredActions = restClient.get()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{userId}",
                        userId)
                .header(HttpHeaders.AUTHORIZATION,
                        "Bearer " + serviceToken.accessToken())
                .retrieve()
                .body(RequiredAction.class);

        boolean setupPending = requiredActions != null &&
                requiredActions.requiredActions() != null &&
                requiredActions.requiredActions().contains("CONFIGURE_TOTP");

        return ResponseEntity.ok(Map.of(
                "success", true,
                "enabled", enabled,
                "setupPending", setupPending
        ));
    }

    public ResponseEntity<Object> disable2fa() {

        String userId = getCurrentUserId();
        ServiceToken serviceToken = getServiceToken();


        List<KeycloakCredential> credentials = restClient.get()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{userId}/credentials",
                        userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                .retrieve()
                .body(new ParameterizedTypeReference<List<KeycloakCredential>>() {});

        if (credentials != null) {
            for (KeycloakCredential credential : credentials) {

                if ("otp".equals(credential.type())) {

                    restClient.delete()
                            .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{userId}/credentials/{credentialId}",
                                    userId, credential.id())
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                            .retrieve()
                            .toBodilessEntity();
                }
            }
        }

        RequiredAction requiredActions = restClient.get()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{userId}",
                        userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                .retrieve()
                .body(RequiredAction.class);

        if (requiredActions == null) {
            throw new IllegalStateException("Keycloak user not found");
        }

        List<String> actions =
                requiredActions.requiredActions() == null
                        ? new ArrayList<>()
                        : new ArrayList<>(requiredActions.requiredActions());

        if (actions.remove("CONFIGURE_TOTP")) {

            restClient.put()
                    .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{userId}",
                            userId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new RequiredAction(actions))
                    .retrieve()
                    .toBodilessEntity();
        }

        return ResponseEntity.ok(Map.of(
                "userId", userId,
                "success", true,
                "message", "2FA disabled successfully"
        ));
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

   public ResponseEntity<Object> updateUserInfo(UpdateInfoDto updateInfoDto){

       ServiceToken serviceToken = getServiceToken();

       String userId = getCurrentUserId();


        KeycloakFormDto user = restClient
                .get()
                .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{user-id}", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
                .retrieve()
                .body(KeycloakFormDto.class);

        if (user == null)
            throw new RestClientResponseException("Registration service failed to retrieve user from keycloak",
                    404, "not found", null, null, null);

        if (updateInfoDto.firstName() != null){
            user.setFirstName(updateInfoDto.firstName());
        }

        if (updateInfoDto.lastName() != null){
            user.setLastName(updateInfoDto.lastName());
        }

       boolean emailChanged =
               updateInfoDto.email() != null &&
                       !updateInfoDto.email().equalsIgnoreCase(user.getEmail());
        if (emailChanged){

            //ADTODO: REPLACE WITH @VALID @NotEmpty...etc
            if (updateInfoDto.password() == null ||
                updateInfoDto.password().isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "current password is required to change email"
                );
            }
//ADTODO: not working
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>(clientCredentials);
            body.set("grant_type", "password");
            body.add("username", user.getUsername());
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
//ADTODO: UPDATING EMAIL DOES NOT WORK
       restClient
               .put()
               .uri("http://keycloak:9090/admin/realms/ft_transcetamol/users/{user-id}", userId)
               .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken.accessToken())
               .contentType(MediaType.APPLICATION_JSON)
               .body(user)
               .retrieve()
               .toBodilessEntity();
        if (emailChanged){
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


    public void                  adminUpdateUser(
            String userId,
            AdminUpdateUserRequest request
    ) {
        UUID id = UUID.fromString(userId);
        ServiceToken token = getServiceToken();

        Map<?, ?> existing = restClient.get()
                .uri(
                        keycloakAdminProperties.serverUrl()
                                + "/admin/realms/{realm}/users/{userId}",
                        keycloakAdminProperties.realm(),
                        id
                )
                .headers(h -> h.setBearerAuth(token.accessToken()))
                .retrieve()
                .body(Map.class);

        if (existing == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid Keycloak response"
            );
        }

        Map<String, Object> changes = new HashMap<>();

        if (request.firstName() != null) {
            if (request.firstName().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "firstName cannot be blank"
                );
            }
            changes.put("firstName", request.firstName());
        }

        if (request.lastName() != null) {
            if (request.lastName().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "lastName cannot be blank"
                );
            }
            changes.put("lastName", request.lastName());
        }

        if (request.email() != null) {
            if (request.email().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "email cannot be blank"
                );
            }

            changes.put("email", request.email());

            if (!request.email().equalsIgnoreCase(
                    Objects.toString(existing.get("email"), "")
            )) {
                changes.put("emailVerified", false);
            }
        }

        if (changes.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No fields to update"
            );
        }

        restClient.put()
                .uri(
                        keycloakAdminProperties.serverUrl()
                                + "/admin/realms/{realm}/users/{userId}",
                        keycloakAdminProperties.realm(),
                        id
                )
                .headers(h -> h.setBearerAuth(token.accessToken()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(changes)
                .retrieve()
                .toBodilessEntity();
    }


    public void                  adminChangeAccess(
            String userId,
            AdminAccessRequest request,
            String adminId
    ) {
        UUID targetId = UUID.fromString(userId);
        UUID callerId = UUID.fromString(adminId);

        if (targetId.equals(callerId) && !request.enabled()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot disable your own account"
            );
        }

        ServiceToken token = getServiceToken();

        // Verify the target user exists.
        restClient.get()
                .uri(
                        keycloakAdminProperties.serverUrl()
                                + "/admin/realms/{realm}/users/{userId}",
                        keycloakAdminProperties.realm(),
                        targetId
                )
                .headers(h -> h.setBearerAuth(token.accessToken()))
                .retrieve()
                .toBodilessEntity();

        restClient.put()
                .uri(
                        keycloakAdminProperties.serverUrl()
                                + "/admin/realms/{realm}/users/{userId}",
                        keycloakAdminProperties.realm(),
                        targetId
                )
                .headers(h -> h.setBearerAuth(token.accessToken()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("enabled", request.enabled()))
                .retrieve()
                .toBodilessEntity();
    }



    public ResponseEntity<Object> changeDoctorAccess(
            UUID userId,
            boolean desiredAccess
    ) {
        ServiceToken serviceToken = getServiceToken();
        String token = serviceToken.accessToken();

        String baseUrl = keycloakAdminProperties.serverUrl()
                + "/admin/realms/"
                + keycloakAdminProperties.realm();

        // Verify the target user exists.
        restClient.get()
                .uri(baseUrl + "/users/{userId}", userId)
                .headers(h -> h.setBearerAuth(token))
                .retrieve()
                .toBodilessEntity();

        String targetRole = desiredAccess
                ? "DOCTOR"
                : "DOCTOR_APPLICANT";

        String previousRole = desiredAccess
                ? "DOCTOR_APPLICANT"
                : "DOCTOR";

        // Retrieve both role representations from Keycloak.
        RealmRole target = getRealmRole(
                baseUrl, targetRole, token
        );

        RealmRole previous = getRealmRole(
                baseUrl, previousRole, token
        );

        String mappingUrl = baseUrl
                + "/users/{userId}/role-mappings/realm";

        // Read directly assigned realm roles.
        List<RealmRole> assignedRoles = restClient.get()
                .uri(mappingUrl, userId)
                .headers(h -> h.setBearerAuth(token))
                .retrieve()
                .body(new ParameterizedTypeReference<List<RealmRole>>() {});

        if (assignedRoles == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to retrieve user roles"
            );
        }

        boolean hasTarget = assignedRoles.stream()
                .anyMatch(role -> targetRole.equals(role.name()));

        boolean hasPrevious = assignedRoles.stream()
                .anyMatch(role -> previousRole.equals(role.name()));

        // Do not modify accounts outside the doctor workflow.
        if (!hasTarget && !hasPrevious) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User has no doctor-related role"
            );
        }

        // Revocation: remove DOCTOR first.
        if (!desiredAccess && hasPrevious) {
            removeRealmRole(baseUrl, userId, previous, token);
        }

        // Add the desired role if it is missing.
        if (!hasTarget) {
            restClient.post()
                    .uri(mappingUrl, userId)
                    .headers(h -> h.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(List.of(target))
                    .retrieve()
                    .toBodilessEntity();
        }

        // Grant: remove DOCTOR_APPLICANT after adding DOCTOR.
        // Revocation: remove any leftover opposite role.
        if (desiredAccess && hasPrevious) {
            removeRealmRole(baseUrl, userId, previous, token);
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "userId", userId,
                "desiredAccess", desiredAccess,
                "role", targetRole,
                "message", desiredAccess
                        ? "Doctor access granted"
                        : "Doctor access revoked"
        ));
    }

    private RealmRole getRealmRole(
            String baseUrl,
            String roleName,
            String token
    ) {
        RealmRole role = restClient.get()
                .uri(baseUrl + "/roles/{roleName}", roleName)
                .headers(h -> h.setBearerAuth(token))
                .retrieve()
                .body(RealmRole.class);

        if (role == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Cannot retrieve realm role: " + roleName
            );
        }

        return role;
    }

    private void removeRealmRole(
            String baseUrl,
            UUID userId,
            RealmRole role,
            String token
    ) {
        restClient.method(HttpMethod.DELETE)
                .uri(
                        baseUrl + "/users/{userId}/role-mappings/realm",
                        userId
                )
                .headers(h -> h.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(role))
                .retrieve()
                .toBodilessEntity();
    }



}

//ADTODO: THE RIGHT STATUS CODE SHOULD BE RETURNED 200, 201...
//ADTODO: WHAT IS AN (EVERY CONCEPT)


