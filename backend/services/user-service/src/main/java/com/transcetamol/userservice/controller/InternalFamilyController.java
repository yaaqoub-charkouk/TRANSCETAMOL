package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.dto.FamilyDtos.*;
import com.transcetamol.userservice.security.FamilyServiceCaller;
import com.transcetamol.userservice.service.FamilyApprovalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequiredArgsConstructor
public class InternalFamilyController {
    private final FamilyApprovalService families;
    private final FamilyServiceCaller caller;
    @PutMapping("/internal/family/approvals/{requestId}")
    public Result approve(@PathVariable UUID requestId, @Valid @RequestBody Approval request, @AuthenticationPrincipal Jwt jwt) {
        caller.administration(jwt);
        return families.apply(requestId, request);
    }
    @GetMapping("/internal/patients/family-candidates")
    public List<Candidate> candidates(@RequestParam String firstName, @RequestParam String lastName,
            @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate dateOfBirth,
            @AuthenticationPrincipal Jwt jwt) {
        caller.administration(jwt);
        return families.candidates(firstName, lastName, dateOfBirth);
    }
    @GetMapping("/internal/family/parents/{parentId}/children/{childId}/approved")
    public boolean approved(@PathVariable UUID parentId, @PathVariable UUID childId, @AuthenticationPrincipal Jwt jwt) {
        caller.reader(jwt);
        return families.link(parentId, childId).approved();
    }
    @GetMapping("/internal/family/parents/{parentId}/children/{childId}/review")
    public Link review(@PathVariable UUID parentId, @PathVariable UUID childId, @AuthenticationPrincipal Jwt jwt) {
        caller.administration(jwt);
        return families.link(parentId, childId);
    }
}
