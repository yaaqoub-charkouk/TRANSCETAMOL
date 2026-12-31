package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.service.DoctorSecretaryService;
import com.transcetamol.userservice.service.DoctorProfileService;
import com.transcetamol.userservice.service.ProfileCompletionService;
import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.service.DoctorPatientService;
import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user/doctors")
public class DoctorController {

    private final DoctorPatientService doctorPatientService;
    private final ProfileCompletionService profileCompletionService;
    private final DoctorProfileService doctorProfileService;
    private final DoctorSecretaryService doctorSecretaryService;

    public DoctorController(DoctorPatientService doctorPatientService,
                            ProfileCompletionService profileCompletionService,
                            DoctorProfileService doctorProfileService,
                            DoctorSecretaryService doctorSecretaryService) {
        this.doctorPatientService = doctorPatientService;
        this.profileCompletionService = profileCompletionService;
        this.doctorProfileService = doctorProfileService;
        this.doctorSecretaryService = doctorSecretaryService;
    }

    @PutMapping("/me/complete-profile")
    public ResponseEntity<Void> completeProfile(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID userId,
            @RequestBody @Valid CompleteDoctorProfileRequest request) {
        profileCompletionService.completeDoctorProfile(userId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<DoctorPublicResponse>> getAllDoctors() {
        return ResponseEntity.ok(doctorProfileService.getAllDoctors());
    }

    @GetMapping("/me")
    public ResponseEntity<DoctorProfileResponse> getDoctorProfile(@AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id) {
        return ResponseEntity.ok(doctorProfileService.getDoctorProfile(id));
    }

    @GetMapping("/{id}/public")
    public ResponseEntity<DoctorPublicResponse> getDoctorPublicProfile(@PathVariable UUID id) {
        return ResponseEntity.ok(doctorProfileService.getDoctorPublicProfile(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DoctorPublicResponse>> searchDoctors(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String specialty,
            @RequestParam(required = false) String consultationMode,
            @RequestParam(required = false) Integer minExperience) {
        return ResponseEntity.ok(doctorProfileService.searchDoctors(name, specialty, consultationMode, minExperience));
    }

    @PutMapping("/me")
    public ResponseEntity<DoctorProfileResponse> updateDoctorProfile(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id,
            @RequestBody @Valid UpdateDoctorProfileRequest request) {
        return ResponseEntity.ok(doctorProfileService.updateDoctorProfile(id, request));
    }

    // Doctor-Patient relationships
    @PostMapping("/me/patients/{patientId}")
    public ResponseEntity<Void> assignPatient(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID doctorId,
            @PathVariable UUID patientId,
            @RequestParam(defaultValue = "false") Boolean primaryDoctor) {
        doctorPatientService.assignPatientToDoctor(doctorId, patientId, primaryDoctor);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/me/patients/{patientId}")
    public ResponseEntity<Void> removePatient(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID doctorId,
            @PathVariable UUID patientId) {
        doctorPatientService.removePatientFromDoctor(doctorId, patientId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/patients")
    public ResponseEntity<DoctorPatientsPageResponse> getDoctorPatients(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID doctorId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) DoctorPatientStatus status,
            @RequestParam(required = false) Boolean primaryDoctor,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(doctorPatientService.getDoctorPatients(
                doctorId, search, status, primaryDoctor, page, size));
    }

    // Doctor-Secretary relationships
    @PostMapping("/me/secretaries")
    public ResponseEntity<Void> assignSecretary(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id,
            @RequestParam UUID secretaryId) {
        doctorSecretaryService.assignSecretaryToDoctor(id, secretaryId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/me/secretaries/{secretaryId}")
    public ResponseEntity<Void> removeSecretary(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id,
            @PathVariable UUID secretaryId) {
        doctorSecretaryService.removeSecretaryFromDoctor(id, secretaryId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/secretaries")
    public ResponseEntity<List<DoctorSecretaryResponse>> getDoctorSecretaries(@AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id) {
        return ResponseEntity.ok(doctorSecretaryService.getDoctorSecretaries(id));
    }
}
