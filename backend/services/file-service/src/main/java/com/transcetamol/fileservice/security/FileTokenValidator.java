package com.transcetamol.fileservice.security;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

public class FileTokenValidator implements OAuth2TokenValidator<Jwt> {
    private final String audience;

    public FileTokenValidator(String audience) {
        this.audience = audience;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        try {
            String subject = jwt.getSubject();
            if (audience != null && !audience.isBlank() && jwt.getAudience() != null
                    && jwt.getAudience().contains(audience)
                    && jwt.getExpiresAt() != null && subject != null
                    && UUID.fromString(subject).toString().equalsIgnoreCase(subject)) {
                return OAuth2TokenValidatorResult.success();
            }
        } catch (IllegalArgumentException ignored) {
        }
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token",
                "Token requires the File Service audience, expiration and a full UUID subject", null));
    }
}
