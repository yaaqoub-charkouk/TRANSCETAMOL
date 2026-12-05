package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.service.ResponsiblePatientService;
import com.transcetamol.userservice.service.ProfileCompletionService;
import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.models.enums.ResponsibleRelationship;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user/responsibles")
public class ResponsibleController {

    private final ProfileCompletionService profileCompletionService;
    private final ResponsiblePatientService responsiblePatientService;

    public ResponsibleController(ProfileCompletionService profileCompletionService,
                                 ResponsiblePatientService responsiblePatientService) {
        this.profileCompletionService = profileCompletionService;
        this.responsiblePatientService = responsiblePatientService;
    }

    @PutMapping("/me/complete-profile")
    public ResponseEntity<Void> completeProfile(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID userId,
            @RequestBody @Valid CompleteResponsibleProfileRequest request) {
        profileCompletionService.completeResponsibleProfile(userId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/me/patients")
    public ResponseEntity<Void> assignPatient(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id,
            @RequestParam UUID patientId,
            @RequestParam ResponsibleRelationship relationship) {
        responsiblePatientService.assignResponsibleToPatient(id, patientId, relationship);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/me/patients/{patientId}")
    public ResponseEntity<Void> removePatient(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id,
            @PathVariable UUID patientId) {
        responsiblePatientService.removeResponsibleFromPatient(id, patientId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/patients")
    public ResponseEntity<List<ResponsiblePatientResponse>> getResponsiblePatients(@AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id) {
        return ResponseEntity.ok(responsiblePatientService.getResponsiblePatients(id));
    }
}
