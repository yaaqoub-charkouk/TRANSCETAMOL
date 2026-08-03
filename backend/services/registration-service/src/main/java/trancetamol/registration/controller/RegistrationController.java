package trancetamol.registration.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import trancetamol.registration.form.RegistrationForm;

@RestController
public class RegistrationController {

    @GetMapping("/register-greeting")
    public String greeting() {
        return "Hello from registration Service";
    }

    @PostMapping("/register")
    public Map<String, Object> saveInfo(@RequestBody RegistrationForm body) {

        //must send to keycloak
        System.out.println("Username: " + body.getUsername());
        System.out.println("Email: " + body.getEmail());
        System.out.println("Password: " + body.getPassword());

        //must send to user service
        System.out.println("First name: " + body.getFirstName());
        System.out.println("Last name: " + body.getLastName());
        System.out.println("Phone: " + body.getPhone());
        System.out.println("Birth date: " + body.getBirthDate());
        System.out.println("Role: " + body.getRole());
        System.out.println("Patient insurance: "
                + body.getPatientInsuranceNumber());
        System.out.println("Doctor license: "
                + body.getDoctorLicenseNumber());
        System.out.println("Terms accepted: "
                + body.isTermsAccepted());

        return Map.of(
        "success", true,
        "message", "Registration request received",
        "username", body.getUsername());
    }
}