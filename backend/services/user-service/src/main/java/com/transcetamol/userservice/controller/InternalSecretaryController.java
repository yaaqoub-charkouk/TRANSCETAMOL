package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.repository.DoctorSecretaryRepository;
import com.transcetamol.userservice.security.FamilyServiceCaller;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class InternalSecretaryController {
    private final DoctorSecretaryRepository assignments;
    private final FamilyServiceCaller callers;
    public record ActiveSecretaries(List<UUID> secretaryIds) {}

    @GetMapping("/internal/doctors/{doctorId}/secretaries/active")
    public ActiveSecretaries active(@PathVariable UUID doctorId, @AuthenticationPrincipal Jwt jwt) {
        callers.appointment(jwt);
        return new ActiveSecretaries(assignments.findActiveSecretaryIds(doctorId));
    }
}
