package trancetamol.registration.controller;



import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import trancetamol.registration.form.UpdatePasswordForm;
import trancetamol.registration.form.RegistrationForm;
import trancetamol.registration.form.UpdateInfoForm;
import trancetamol.registration.service.RegistrationService;

@AllArgsConstructor
@RestController
@RequestMapping("/api/registration")
public class RegistrationController {

    private final RegistrationService registrationService;

    @PostMapping("/register")
    public ResponseEntity<Object> saveInfo(@Valid @RequestBody RegistrationForm registrationForm) {

        return registrationService.createUser(registrationForm);
    }

    @GetMapping("/send-email-verification/{userId}")
    public ResponseEntity<Object> greeting(@PathVariable String userId) {
        return registrationService.sendVerificationLink(userId);
    }


    @GetMapping("/email-verification/status/{userId}")
    public ResponseEntity<Object> checkEmailStatus(@PathVariable String userId) {

        return registrationService.checkEmailVerificationState(userId);
    }

   @PostMapping("/2fa/enable")
   public ResponseEntity<Object> enable2fa(){
       return registrationService.enable2fa();
   }

    @GetMapping("/2fa/state")
    public ResponseEntity<Object> check2faState() {
        return registrationService.check2faState();
    }

    @DeleteMapping("/2fa/disable")
    public ResponseEntity<Object> disable2fa() {
        return registrationService.disable2fa();
    }

   @DeleteMapping("/delete-user")
   public ResponseEntity<Object> deleteUser(@AuthenticationPrincipal Jwt jwt){
    return registrationService.deleteUser(jwt.getSubject());
   }

//   @PutMapping("/doctore-role/update/{userId}")
//   public ResponseEntity<Object> updateDoctorRole(@PathVariable String userId){
//    return registrationService.updateDoctorRole(userId);
//   }

   @PatchMapping("user-info/update")
   public ResponseEntity<Object> updateUserInfo(@RequestBody UpdateInfoForm updateInfoForm) {
        return registrationService.updateUserInfo(updateInfoForm);

   }

   @PutMapping("password/update/{userId}")
    public ResponseEntity<Object> updatePassword(@PathVariable String userId, @RequestBody UpdatePasswordForm updatePasswordForm){
        return registrationService.updatePassword(userId, updatePasswordForm);
   }
} 