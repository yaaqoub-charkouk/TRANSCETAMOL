package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import com.transcetamol.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID userId,
            @RequestBody @Valid CompletePatientProfileRequest request) {
        userService.completePatientProfile(userId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<PatientProfileResponse> getPatientProfile(@AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id) {
        return ResponseEntity.ok(userService.getPatientProfile(id));
    }

    @PutMapping("/me")
    public ResponseEntity<PatientProfileResponse> updatePatientProfile(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id,
            @RequestBody @Valid UpdatePatientProfileRequest request) {
        return ResponseEntity.ok(userService.updatePatientProfile(id, request));
    }

    @GetMapping("/me/doctors")
    public ResponseEntity<List<PatientDoctorResponse>> getPatientDoctors(
            @AuthenticationPrincipal(
                    expression = "T(java.util.UUID).fromString(subject)"
            ) UUID patientId,
            @RequestParam(required = false) DoctorPatientStatus status) {

        return ResponseEntity.ok(userService.getPatientDoctors(patientId, status));
    }

    @GetMapping("/me/responsibles")
    public ResponseEntity<List<ResponsiblePatientResponse>> getPatientResponsibles(@AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id) {
        return ResponseEntity.ok(userService.getPatientResponsibles(id));
    }
}
