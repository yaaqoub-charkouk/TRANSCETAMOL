package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/internal/patients")
public class InternalPatientController {

    private final UserService userService;

    public InternalPatientController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientProfileResponse> getPatientProfile(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getInternalPatientProfile(id));
    }

    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> patientExists(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.patientExists(id));
    }
}
