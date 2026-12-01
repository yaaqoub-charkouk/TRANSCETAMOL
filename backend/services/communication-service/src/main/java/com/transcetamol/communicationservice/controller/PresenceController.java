package com.transcetamol.communicationservice.controller;
import com.transcetamol.communicationservice.service.PresenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class PresenceController {
    private final PresenceService presence;
    @GetMapping("/api/chat/presence")
    public List<PresenceService.Presence> get(JwtAuthenticationToken caller, @RequestParam List<UUID> userIds) {
        return presence.get(caller, userIds);
    }
}
