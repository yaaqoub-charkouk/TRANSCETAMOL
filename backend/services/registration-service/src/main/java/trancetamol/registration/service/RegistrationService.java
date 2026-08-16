package trancetamol.registration.service;

import trancetamol.registration.form.RegistrationForm;
import trancetamol.registration.mapper.KeycloakMapper;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class RegistrationService {
    
    private final KeycloakAdminService  keycloakAdminService;
    private final KeycloakMapper        keycloakMapper;
    private final UserService           userService;


    public RegistrationService(KeycloakAdminService keycloakAdminService, KeycloakMapper keycloakMapper, UserService  userService){
        this.keycloakAdminService = keycloakAdminService;
        this.keycloakMapper = keycloakMapper;
        this.userService = userService;
    }
    public ResponseEntity<Object> createUser(RegistrationForm registrationForm){

        return keycloakAdminService.createUser(keycloakMapper.toDto(registrationForm), registrationForm);
    }

    public ResponseEntity<Object> checkEmailVerificationState(String userId){
        return userService.handleEmailVerificationState(userId);
    }

}
