package com.transcetamol.doctorverificationservice.controller;

import com.transcetamol.doctorverificationservice.exception.VerificationForbiddenException;
import org.springframework.stereotype.Component;

@Component
public class ActorGuard {

    /**
     * The gateway injects the canonical User Service UUID (X-User-Id) and role claim
     * (X-User-Role). Roles are enforced only when the gateway provides them, so that
     * local development and direct service access remain possible.
     */
    public void requireRole(String providedRole, String required) {
        if (providedRole == null || providedRole.isBlank()) {
            return;
        }
        if (!providedRole.contains(required)) {
            throw new VerificationForbiddenException("Role " + required + " is required");
        }
    }
}