package transcetamol.medical.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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

        return consultationService.getConsultationDetails(
                consultationId,
                userId
        );
    }





    // POST /start



    // GET /{consultationId}/details

    // GET /{consultationId}/timeline

    // PATCH /{consultationId}

    // POST /{consultationId}/close
}