package trancetamol.registration.controller;



import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import trancetamol.registration.form.RegistrationForm;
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

    //ADTODO : REMOVE IT IF no longer NEEDED
    @GetMapping("/email-verification/status/{userId}")
    public ResponseEntity<Object> checkEmailstate(@PathVariable String userId) {

        return registrationService.checkEmailVerificationState(userId);
    }

   @PostMapping("/2fa/enable")
   public ResponseEntity<Object> enable2fa(){
       return registrationService.enable2fa();
   }

   @DeleteMapping("/delete-user")//ADTODO: here
   public ResponseEntity<Object> deleteUser(@AuthenticationPrincipal Jwt jwt){
    return new ResponseEntity<>(null);
   }

   @PutMapping("/doctore-role/update/{userId}")
   public ResponseEntity<Object> updateDoctorRole(@PathVariable String userId){
    return registrationService.updateDoctorRole(userId);
   }
} 