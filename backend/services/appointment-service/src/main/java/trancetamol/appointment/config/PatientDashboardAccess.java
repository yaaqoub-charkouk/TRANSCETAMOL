
package trancetamol.appointment.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("patientDashboardAccess")
public class PatientDashboardAccess {

    public boolean canReadPatient(
            UUID patientId,
            Authentication authentication
    ) {
        if (patientId == null
                || authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return false;
        }

        boolean hasPatientRole =
                authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority()
                                        .equals("ROLE_PATIENT")
                        );

        if (!hasPatientRole) {
            return false;
        }

        try {
            UUID authenticatedPatientId =
                    UUID.fromString(jwt.getSubject());

            return authenticatedPatientId.equals(patientId);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
