package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.service.PhoneVerificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/user/users/me/phone-verification")
@RequiredArgsConstructor
public class PhoneVerificationController {
    private final PhoneVerificationService service;
    public record SendRequest(@NotBlank String phoneNumber) {}
    public record CheckRequest(@NotBlank String phoneNumber, @NotBlank @Pattern(regexp = "[0-9]{6}") String code) {}
    @PostMapping("/send")
    public PhoneVerificationService.Sent send(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SendRequest request) {
        return service.send(UUID.fromString(jwt.getSubject()), request.phoneNumber());
    }
    @PostMapping("/check")
    public PhoneVerificationService.Status check(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CheckRequest request) {
        return service.check(UUID.fromString(jwt.getSubject()), request.phoneNumber(), request.code());
    }
    @GetMapping
    public PhoneVerificationService.Status status(@AuthenticationPrincipal Jwt jwt) {
        return service.status(UUID.fromString(jwt.getSubject()));
    }
}
