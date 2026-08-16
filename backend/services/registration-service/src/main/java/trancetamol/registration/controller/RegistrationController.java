package trancetamol.registration.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import jakarta.validation.Valid;
import trancetamol.registration.form.RegistrationForm;
import trancetamol.registration.service.RegistrationService;

@RestController
public class RegistrationController {

    private final RegistrationService registrationService;
    

    public RegistrationController(RegistrationService registrationService){
        this.registrationService = registrationService;
    }

    @GetMapping("/register-greeting")
    public Map<String, String> greeting() {
        RestClient client =  RestClient.create();
        String response = client
        .post()
        .uri("http://user_service:8081")
        .retrieve()
        .body(String.class);
        return  Map.of("regesration: ","response from user Service: " + response);
    }

    @PostMapping("/register")
    public ResponseEntity<Object> saveInfo(@Valid @RequestBody RegistrationForm registrationForm) {

        return registrationService.createUser(registrationForm);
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
