package transcetamol.medical.controllers.internal;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.AccessDeniedException;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.dto.vaccination.DashboardRemindersResponse;
import transcetamol.medical.security.JwtRoleExtractor;
import transcetamol.medical.services.MedicalFolderService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/patients")
public class InternalPatientDashboardController {

    private final MedicalFolderService medicalFolderService;

    private final JwtRoleExtractor jwtRoleExtractor;

    @GetMapping("/{patientId}/dashboard/reminders")
    public DashboardRemindersResponse getPatientDashboardReminders(
            @PathVariable("patientId") UUID patientId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        if (jwtRoleExtractor.extractRole(jwt) != Role.PATIENT
                || !patientId.toString().equals(jwt.getSubject())) {
            throw new AccessDeniedException("Access denied");
        }

        return medicalFolderService.getDashboardReminders(patientId);
    }
}
