package trancetamol.registration.service;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import trancetamol.registration.form.UpdatePasswordForm;
import trancetamol.registration.form.RegistrationForm;
import trancetamol.registration.form.UpdateInfoForm;
import trancetamol.registration.mapper.KeycloakMapper;
import trancetamol.registration.mapper.UpdateInfoMapper;
import trancetamol.registration.mapper.UpdatePasswordMapper;

@Service
@AllArgsConstructor
public class RegistrationService {
    
    private final KeycloakAdminService  keycloakAdminService;
    private final KeycloakMapper        keycloakMapper;
    private final UpdateInfoMapper      updateInfoMapper;
    private final UpdatePasswordMapper  updatePasswordMapper;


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

    public ResponseEntity<Object> check2faState(){
        return keycloakAdminService.check2faState();
    }

    public ResponseEntity<Object> disable2fa(){
        return keycloakAdminService.disable2fa();
    }

    public ResponseEntity<Object> updateDoctorRole(String userId){
         return keycloakAdminService.updateDoctorRole(userId);
    }

    public ResponseEntity<Object> deleteUser(String userId){
        return keycloakAdminService.deleteUser(userId);
    }

    public ResponseEntity<Object> updateUserInfo( UpdateInfoForm updateInfoForm){
        return keycloakAdminService.updateUserInfo(updateInfoMapper.toDto(updateInfoForm));
    }

    public ResponseEntity<Object> updatePassword(String userId, UpdatePasswordForm updatePasswordForm){
        return keycloakAdminService.updatePassword(userId, updatePasswordMapper.toDto(updatePasswordForm));
    }

    
}
// Consumer<>; ---->Accept()
// Predicate<>;----> test()
// Function<>; ----> apply()
// Supplier<>; ---> get()  

