package com.transcetamol.doctorverificationservice.controller;

import com.transcetamol.doctorverificationservice.exception.VerificationForbiddenException;
import org.springframework.stereotype.Component;

@Component
public class ActorGuard {

    public void requireRole(String providedRole, String required) {
        if (providedRole == null || java.util.Arrays.stream(providedRole.split(","))
                .map(String::trim).noneMatch(required::equals)) {
            throw new VerificationForbiddenException("Role " + required + " is required");
        }
    }
}
