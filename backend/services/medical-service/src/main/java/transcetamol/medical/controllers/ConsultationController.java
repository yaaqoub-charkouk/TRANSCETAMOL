package transcetamol.medical.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import transcetamol.medical.dto.consultation.ConsultationDetailsResponse;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.services.ConsultationService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;


    // GET /{consultationId}
    @GetMapping("/{consultationId}")
    public ConsultationDetailsResponse getConsultation(
            @PathVariable UUID consultationId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(
                jwt.getClaimAsString("userId")
        );

        // get the user role :
        String    roleClaim = jwt.getClaimAsString("role");
        Role        role = Role.valueOf(roleClaim);

        return consultationService.getConsultationDetails(
                consultationId,
                userId,
                role
        );
    }





    // POST /start



    // GET /{consultationId}/details

    // GET /{consultationId}/timeline

    // PATCH /{consultationId}

    // POST /{consultationId}/close
}