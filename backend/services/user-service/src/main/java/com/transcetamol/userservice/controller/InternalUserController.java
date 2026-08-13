package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/internal/users")
public class InternalUserController {

    private final UserService userService;

    public InternalUserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UUID> createUserProfile(@Valid @RequestBody CreateUserProfileRequest request) {
        return ResponseEntity.ok(userService.createUserProfile(request));
    }

    @PutMapping("/{id}/email-verification")
    public ResponseEntity<Void> setEmailVerified(
            @PathVariable UUID id,
            @RequestBody SetEmailVerifiedRequest request) {
        userService.setEmailVerified(id, request.isVerified());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/phone-verification")
    public ResponseEntity<Void> setPhoneVerified(
            @PathVariable UUID id,
            @RequestBody SetPhoneVerifiedRequest request) {
        userService.setPhoneVerified(id, request.isVerified());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/{id}/summary")
    public ResponseEntity<UserSummaryResponse> getUserSummary(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUserSummary(id));
    }

    @GetMapping("/batch")
    public ResponseEntity<List<UserSummaryResponse>> getUsersBatch(@RequestParam List<UUID> ids) {
        return ResponseEntity.ok(userService.getUsersBatch(ids));
    }

    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> userExists(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.userExists(id));
    }
}
