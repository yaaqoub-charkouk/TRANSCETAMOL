package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user/patients")
public class PatientController {

    private final UserService userService;

    public PatientController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/me/complete-profile")
    public ResponseEntity<Void> completeProfile(
            @org.springframework.security.core.annotation.AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID userId,
            @RequestBody @Valid CompletePatientProfileRequest request) {
        userService.completePatientProfile(userId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientProfileResponse> getPatientProfile(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getPatientProfile(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updatePatientProfile(
            @PathVariable UUID id,
            @RequestBody @Valid UpdatePatientProfileRequest request) {
        userService.updatePatientProfile(id, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{patientId}/doctors")
    public ResponseEntity<List<DoctorPatientResponse>> getPatientDoctors(@PathVariable UUID patientId) {
        return ResponseEntity.ok(userService.getPatientDoctors(patientId));
    }

    @GetMapping("/{id}/responsibles")
    public ResponseEntity<List<ResponsiblePatientResponse>> getPatientResponsibles(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getPatientResponsibles(id));
    }
}
