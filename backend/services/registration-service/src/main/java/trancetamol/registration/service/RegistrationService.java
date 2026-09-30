package trancetamol.registration.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import trancetamol.registration.form.RegistrationForm;
import trancetamol.registration.mapper.KeycloakMapper;

@Service
public class RegistrationService {
    
    private final KeycloakAdminService  keycloakAdminService;
    private final KeycloakMapper        keycloakMapper;


    public RegistrationService(KeycloakAdminService keycloakAdminService, KeycloakMapper keycloakMapper){
        this.keycloakAdminService = keycloakAdminService;
        this.keycloakMapper = keycloakMapper;
    }
    public ResponseEntity<Object> createUser(RegistrationForm registrationForm){

        return keycloakAdminService.createUser(keycloakMapper.toDto(registrationForm), registrationForm);
    }
    
    public ResponseEntity<Object> sendVerificationLink(String userId){

        return keycloakAdminService.sendVerificationLink(userId);
    }

    public ResponseEntity<Object> checkEmailVerificationState(String userId){
        return keycloakAdminService.checkEmailVerificationState(userId);
    }

    public ResponseEntity<Object> enable2fa(){
        return keycloakAdminService.enable2fa();
    }

    public ResponseEntity<Object> updateDoctorRole(String userId){
         return keycloakAdminService.updateDoctorRole(userId);
    }

    public ResponseEntity<Object> deleteUser(String userId){
        return keycloakAdminService.deleteUser(userId);
    }
    
    
    //ADTODO: DELETE UPDATE
    
}
// Consumer<>; ---->Accept()
// Predicate<>;----> test()
// Function<>; ----> apply()
// Supplier<>; ---> get()  

