package com.transcetamol.userservice.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Component
public class FamilyServiceCaller {
    private final String administration;
    private final String appointment;
    private final String medical;
    public FamilyServiceCaller(@Value("${family.clients.administration:administration_service}") String administration,
            @Value("${family.clients.appointment:appointment_service}") String appointment,
            @Value("${family.clients.medical:medical_service}") String medical) {
        this.administration = administration; this.appointment = appointment; this.medical = medical;
    }
    public void administration(Jwt jwt) { require(jwt, administration); }
    public void appointment(Jwt jwt) { require(jwt, appointment); }
    public void medical(Jwt jwt) { require(jwt, medical); }
    public void reader(Jwt jwt) { require(jwt, administration, appointment, medical); }
    private void require(Jwt jwt, String... allowed) {
        // Only service-account tokens from the explicitly configured producer clients.
        if (jwt != null && ("service-account-" + jwt.getClaimAsString("azp")).equals(jwt.getClaimAsString("preferred_username"))) {
            for (String client : allowed) if (client.equals(jwt.getClaimAsString("azp"))) return;
        }
        throw new ResponseStatusException(FORBIDDEN, "Authorized service account required");
    }
}
