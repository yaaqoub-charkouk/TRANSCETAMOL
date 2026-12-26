package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.repository.DoctorPatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@RestController
@RequiredArgsConstructor
public class AcceptedFriendIdsController {
    private final DoctorPatientRepository friendships;
    @Value("${family.clients.communication:communication_service}") private String communicationClient;

    @GetMapping("/internal/friendships/users/{userId}/accepted")
    public List<UUID> accepted(@PathVariable UUID userId, @RequestParam String role, @AuthenticationPrincipal Jwt jwt) {
        String client = jwt == null ? null : jwt.getClaimAsString("azp");
        if (!communicationClient.equals(client) || !("service-account-" + client).equals(jwt.getClaimAsString("preferred_username")))
            throw new ResponseStatusException(FORBIDDEN, "Communication service account required");
        return switch (role) {
            case "DOCTOR" -> friendships.findAcceptedPatientIds(userId);
            case "PATIENT" -> friendships.findAcceptedDoctorIds(userId);
            default -> throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid role");
        };
    }
}
