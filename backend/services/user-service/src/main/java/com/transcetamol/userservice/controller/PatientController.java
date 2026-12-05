package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.service.ResponsiblePatientService;
import com.transcetamol.userservice.service.PatientProfileService;
import com.transcetamol.userservice.service.ProfileCompletionService;
import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import com.transcetamol.userservice.service.DoctorPatientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user/patients")
public class PatientController {

    private final DoctorPatientService doctorPatientService;
    private final ProfileCompletionService profileCompletionService;
    private final PatientProfileService patientProfileService;
    private final ResponsiblePatientService responsiblePatientService;

    public PatientController(DoctorPatientService doctorPatientService,
                             ProfileCompletionService profileCompletionService,
                             PatientProfileService patientProfileService,
                             ResponsiblePatientService responsiblePatientService) {
        this.doctorPatientService = doctorPatientService;
        this.profileCompletionService = profileCompletionService;
        this.patientProfileService = patientProfileService;
        this.responsiblePatientService = responsiblePatientService;
    }

    @PutMapping("/me/complete-profile")
    public ResponseEntity<Void> completeProfile(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID userId,
            @RequestBody @Valid CompletePatientProfileRequest request) {
        profileCompletionService.completePatientProfile(userId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<PatientProfileResponse> getPatientProfile(@AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id) {
        return ResponseEntity.ok(patientProfileService.getPatientProfile(id));
    }

    @PutMapping("/me")
    public ResponseEntity<PatientProfileResponse> updatePatientProfile(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id,
            @RequestBody @Valid UpdatePatientProfileRequest request) {
        return ResponseEntity.ok(patientProfileService.updatePatientProfile(id, request));
    }

    @GetMapping("/me/doctors")
    public ResponseEntity<List<PatientDoctorResponse>> getPatientDoctors(
            @AuthenticationPrincipal(
                    expression = "T(java.util.UUID).fromString(subject)"
            ) UUID patientId,
            @RequestParam(required = false) DoctorPatientStatus status) {

        return ResponseEntity.ok(doctorPatientService.getPatientDoctors(patientId, status));
    }

    @GetMapping("/me/responsibles")
    public ResponseEntity<List<ResponsiblePatientResponse>> getPatientResponsibles(@AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id) {
        return ResponseEntity.ok(responsiblePatientService.getPatientResponsibles(id));
    }
}
