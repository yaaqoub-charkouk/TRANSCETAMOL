package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user/doctors")
public class DoctorController {

    private final UserService userService;

    public DoctorController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/me/complete-profile")
    public ResponseEntity<Void> completeProfile(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID userId,
            @RequestBody @Valid CompleteDoctorProfileRequest request) {
        userService.completeDoctorProfile(userId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<DoctorPublicResponse>> getAllDoctors() {
        return ResponseEntity.ok(userService.getAllDoctors());
    }

    @GetMapping("/me")
    public ResponseEntity<DoctorProfileResponse> getDoctorProfile(@AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id) {
        return ResponseEntity.ok(userService.getDoctorProfile(id));
    }

    @GetMapping("/{id}/public")
    public ResponseEntity<DoctorPublicResponse> getDoctorPublicProfile(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getDoctorPublicProfile(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DoctorPublicResponse>> searchDoctors(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String specialty,
            @RequestParam(required = false) String consultationMode,
            @RequestParam(required = false) Integer minExperience) {
        return ResponseEntity.ok(userService.searchDoctors(name, specialty, consultationMode, minExperience));
    }

    @PutMapping("/me")
    public ResponseEntity<Void> updateDoctorProfile(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id,
            @RequestBody @Valid UpdateDoctorProfileRequest request) {
        userService.updateDoctorProfile(id, request);
        return ResponseEntity.ok().build();
    }

    // Doctor-Patient relationships
    @PostMapping("/me/patients/{patientId}")
    public ResponseEntity<Void> assignPatient(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID doctorId,
            @PathVariable UUID patientId,
            @RequestParam(defaultValue = "false") Boolean primaryDoctor) {
        userService.assignPatientToDoctor(doctorId, patientId, primaryDoctor);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/me/patients/{patientId}")
    public ResponseEntity<Void> removePatient(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID doctorId,
            @PathVariable UUID patientId) {
        userService.removePatientFromDoctor(doctorId, patientId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/patients")
    public ResponseEntity<List<DoctorPatientResponse>> getDoctorPatients(@AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID doctorId) {
        return ResponseEntity.ok(userService.getDoctorPatients(doctorId));
    }

    // Doctor-Secretary relationships
    @PostMapping("/me/secretaries")
    public ResponseEntity<Void> assignSecretary(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id,
            @RequestParam UUID secretaryId) {
        userService.assignSecretaryToDoctor(id, secretaryId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/me/secretaries/{secretaryId}")
    public ResponseEntity<Void> removeSecretary(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id,
            @PathVariable UUID secretaryId) {
        userService.removeSecretaryFromDoctor(id, secretaryId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/secretaries")
    public ResponseEntity<List<DoctorSecretaryResponse>> getDoctorSecretaries(@AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id) {
        return ResponseEntity.ok(userService.getDoctorSecretaries(id));
    }
}
