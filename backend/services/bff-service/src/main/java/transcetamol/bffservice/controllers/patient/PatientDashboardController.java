package transcetamol.bffservice.controllers.patient;


import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import transcetamol.bffservice.dto.dashboard.PatientDashboardResponse;
import transcetamol.bffservice.services.patient.PatientDashboardService;

import java.util.List;
import java.util.Map;
import java.util.UUID;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bff/patient/dashboard")
public class PatientDashboardController {

    private final PatientDashboardService patientDashboardService;


    @GetMapping
    public ResponseEntity<PatientDashboardResponse> getDashboard(
            @AuthenticationPrincipal Jwt jwt
    ) {

        if (!(jwt.getClaim("realm_access") instanceof Map<?, ?> realm)
                || !(realm.get("roles") instanceof List<?> roles)
                || !roles.contains("PATIENT")) {
            throw new AccessDeniedException("Patient role required");
        }

        UUID patientId;
        try {
            patientId = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new AccessDeniedException("Invalid patient identity");
        }

        PatientDashboardResponse dashboard = patientDashboardService.getDashboard(
                patientId,
                jwt.getTokenValue()
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(dashboard);
    }
}
