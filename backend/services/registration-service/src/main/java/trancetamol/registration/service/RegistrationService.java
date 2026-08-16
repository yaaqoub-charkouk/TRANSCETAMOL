package trancetamol.registration.service;

import trancetamol.registration.form.RegistrationForm;
import trancetamol.registration.mapper.KeycloakMapper;
import trancetamol.registration.mapper.UserServiceMapper;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class RegistrationService {
    
    private final KeycloakAdminService keycloakAdminService;
    private final KeycloakMapper       keycloakMapper;

    public RegistrationService(KeycloakAdminService keycloakAdminService, KeycloakMapper keycloakMapper, UserServiceMapper  userServiceMapper){
        this.keycloakAdminService = keycloakAdminService;
        this.keycloakMapper = keycloakMapper;
    }
    public ResponseEntity<Object> createUser(RegistrationForm registrationForm){

        return keycloakAdminService.createUser(keycloakMapper.toDto(registrationForm), registrationForm);
    }

}
