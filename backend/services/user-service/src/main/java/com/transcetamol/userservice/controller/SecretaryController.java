package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.service.DoctorSecretaryService;
import com.transcetamol.userservice.service.ProfileCompletionService;
import com.transcetamol.userservice.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user/secretaries")
public class SecretaryController {

    private final ProfileCompletionService profileCompletionService;
    private final DoctorSecretaryService doctorSecretaryService;

    public SecretaryController(ProfileCompletionService profileCompletionService,
                               DoctorSecretaryService doctorSecretaryService) {
        this.profileCompletionService = profileCompletionService;
        this.doctorSecretaryService = doctorSecretaryService;
    }

    @PutMapping("/me/complete-profile")
    public ResponseEntity<Void> completeProfile(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID userId,
            @RequestBody @Valid CompleteSecretaryProfileRequest request) {
        profileCompletionService.completeSecretaryProfile(userId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me/doctors")
    public ResponseEntity<List<DoctorSecretaryResponse>> getSecretaryDoctors(@AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID id) {
        return ResponseEntity.ok(doctorSecretaryService.getSecretaryDoctors(id));
    }
}
