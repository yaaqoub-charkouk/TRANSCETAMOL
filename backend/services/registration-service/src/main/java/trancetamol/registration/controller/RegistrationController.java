package trancetamol.registration.controller;



import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import trancetamol.registration.form.RegistrationForm;
import trancetamol.registration.service.RegistrationService;

@RestController
@RequestMapping("/api/registration")
public class RegistrationController {

    private final RegistrationService registrationService;
    

    public RegistrationController(RegistrationService registrationService){
        this.registrationService = registrationService;
    }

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

}


        // //must send to keycloak
        // System.out.println("Username: " + body.getUsername());
        // System.out.println("Email: " + body.getEmail());
        // System.out.println("Password: " + body.getPassword());
        // // System.out.println("First name: " + body.getFirstName());
        // // System.out.println("Last name: " + body.getLastName());

        // //must send to user service
        // // System.out.println("Username: " + body.getUsername());
        // // System.out.println("Email: " + body.getEmail());
        // // System.out.println("Password: " + body.getPassword());
        // System.out.println("First name: " + body.getFirstName());
        // System.out.println("Last name: " + body.getLastName());
        // System.out.println("Phone: " + body.getPhone());
        // System.out.println("Birth date: " + body.getBirthDate());
        // System.out.println("Role: " + body.getRole());
        // System.out.println("Patient insurance: "
        //         + body.getPatientInsuranceNumber());
        // System.out.println("Doctor license: "
        //         + body.getDoctorLicenseNumber());
        // System.out.println("Terms accepted: "
        //         + body.isTermsAccepted());
