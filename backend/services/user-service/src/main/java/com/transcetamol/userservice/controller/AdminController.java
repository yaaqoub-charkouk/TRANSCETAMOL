package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.service.ProfileCompletionService;
import com.transcetamol.userservice.dto.CompleteAdminProfileRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/user/admins")
public class AdminController {

    private final ProfileCompletionService profileCompletionService;

    public AdminController(ProfileCompletionService profileCompletionService) {
        this.profileCompletionService = profileCompletionService;
    }

    @PutMapping("/me/complete-profile")
    public ResponseEntity<Void> completeProfile(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID userId,
            @RequestBody @Valid CompleteAdminProfileRequest request) {
        profileCompletionService.completeAdminProfile(userId, request);
        return ResponseEntity.ok().build();
    }
}
