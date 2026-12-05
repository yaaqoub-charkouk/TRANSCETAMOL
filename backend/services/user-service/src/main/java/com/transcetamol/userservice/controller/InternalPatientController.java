package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.service.PatientProfileService;
import com.transcetamol.userservice.dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/internal/patients")
public class InternalPatientController {

    private final PatientProfileService patientProfileService;

    public InternalPatientController(PatientProfileService patientProfileService) {
        this.patientProfileService = patientProfileService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientProfileResponse> getPatientProfile(@PathVariable UUID id) {
        return ResponseEntity.ok(patientProfileService.getInternalPatientProfile(id));
    }

    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> patientExists(@PathVariable UUID id) {
        return ResponseEntity.ok(patientProfileService.patientExists(id));
    }
}
