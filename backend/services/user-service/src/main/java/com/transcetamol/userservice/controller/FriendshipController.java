package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.dto.ChatContactResponse;
import com.transcetamol.userservice.dto.FriendResponse;
import com.transcetamol.userservice.models.enums.FriendshipStatus;
import com.transcetamol.userservice.service.FriendshipService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequiredArgsConstructor
public class FriendshipController {
    private final FriendshipService friends;
    private UUID caller(Jwt jwt, String role) {
        if (jwt == null || !(jwt.getClaim("realm_access") instanceof Map<?,?> access)
                || !(access.get("roles") instanceof List<?> roles) || !roles.contains(role))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Required role: " + role);
        return UUID.fromString(jwt.getSubject());
    }
    @PostMapping("/api/user/patients/me/friends/{doctorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void request(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID doctorId) {
        friends.request(caller(jwt, "PATIENT"), doctorId);
    }
    @PostMapping("/api/user/doctors/me/friends/{patientId}/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void accept(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID patientId) {
        friends.accept(caller(jwt, "DOCTOR"), patientId);
    }
    @DeleteMapping("/api/user/patients/me/friends/{doctorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void patientRemove(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID doctorId) {
        friends.remove(doctorId, caller(jwt, "PATIENT"));
    }
    @DeleteMapping("/api/user/doctors/me/friends/{patientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void doctorRemove(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID patientId) {
        friends.remove(caller(jwt, "DOCTOR"), patientId);
    }

    @GetMapping("/api/user/patients/me/chat-contacts")
    public List<ChatContactResponse> getPatientChatContacts(@AuthenticationPrincipal Jwt jwt) {
        return friends.getPatientChatContacts(caller(jwt, "PATIENT"));
    }

    @GetMapping("/api/user/patients/me/friends")
    public List<FriendResponse> patientList(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "ACCEPTED") FriendshipStatus status) {
        return friends.list(caller(jwt, "PATIENT"), false, status);
    }
    @GetMapping("/api/user/doctors/me/friends")
    public List<FriendResponse> doctorList(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "ACCEPTED") FriendshipStatus status) {
        return friends.list(caller(jwt, "DOCTOR"), true, status);
    }
    @GetMapping("/internal/friendships/me/accepted")
    public boolean accepted(@AuthenticationPrincipal Jwt jwt, @RequestParam List<UUID> userIds) {
        var access = jwt == null ? null : jwt.getClaimAsMap("realm_access");
        boolean doctor = access != null && access.get("roles") instanceof List<?> roles && roles.contains("DOCTOR");
        return friends.allAccepted(caller(jwt, doctor ? "DOCTOR" : "PATIENT"), doctor, userIds);
    }
}
