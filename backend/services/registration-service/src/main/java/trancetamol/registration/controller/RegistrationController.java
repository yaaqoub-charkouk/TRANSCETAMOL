package trancetamol.registration.controller;



import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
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

    @GetMapping("/email-verification/status/{userId}")
    public ResponseEntity<Object> checkEmailstate(@PathVariable String userId) {

        return registrationService.checkEmailVerificationState(userId);
    }

//    @PostMapping("2fa/enable")
//    public ResponseEntity<Object> enable2fa(){
//        return registrationService.enable2fa();
//    }
}
