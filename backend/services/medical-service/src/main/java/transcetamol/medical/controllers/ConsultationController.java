package transcetamol.medical.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import transcetamol.medical.dto.consultation.*;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.services.ConsultationService;

import java.util.Locale;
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
        String roleClaim = jwt.getClaimAsString("role");
        Role role = Role.valueOf(roleClaim);

        return consultationService.getConsultationDetails(
                consultationId,
                userId,
                role
        );
    }

    @PostMapping
    public ResponseEntity<StartConsultationResponse> startConsultation(
            @Valid @RequestBody StartConsultationRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID userId = UUID.fromString(
                jwt.getClaimAsString("userId")
        );

        String roleClaim = jwt.getClaimAsString("role");
        Role role = Role.valueOf(roleClaim);


        StartConsultationResponse response =
                consultationService.startConsultation(
                        request,
                        userId,
                        role
                );
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PatchMapping("/{consultationId}/chief-complaint")
    public ResponseEntity<UpdateChiefComplaintResponse> updateChiefComplaint(
            @PathVariable UUID consultationId,
            @Valid @RequestBody UpdateChiefComplaintRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getClaimAsString("userId")
        );

        String roleClaim = jwt.getClaimAsString("role");
        Role role = Role.valueOf(roleClaim);

        UpdateChiefComplaintResponse response =
                consultationService.updateChiefComplaint(
                        consultationId,
                        request,
                        doctorId,
                        role
                );

        return ResponseEntity.ok(response);
    }

}


//    POST   /consultations
//    PATCH  /consultations/{id}
//
//    PUT    /consultations/{id}/assessment
//
//    POST   /consultations/{id}/diagnoses
//    PATCH  /consultations/{id}/diagnoses/{diagnosisId}
//    DELETE /consultations/{id}/diagnoses/{diagnosisId}
//
//    POST   /consultations/{id}/prescription
//    PATCH  /consultations/{id}/prescription
//    POST   /consultations/{id}/prescription/items
//    PATCH  /consultations/{id}/prescription/items/{itemId}
//    DELETE /consultations/{id}/prescription/items/{itemId}
//    POST   /consultations/{id}/prescription/finalize
//    POST   /consultations/{id}/prescription/cancel
//
//    POST   /consultations/{id}/treatments
//    POST   /consultations/{id}/treatments/{treatmentId}/events
//
//    POST   /consultations/{id}/allergies
//    PATCH  /consultations/{id}/allergies/{allergyId}
//
//    POST   /consultations/{id}/vaccinations
//    PATCH  /consultations/{id}/vaccinations/{vaccinationId}
//
//    POST   /consultations/{id}/reports
//
//    PUT    /consultations/{id}/note
//
//    POST   /consultations/{id}/close
//
//    GET    /prescriptions/{id}/pdf


    // POST /start



    // GET /{consultationId}/details

    // GET /{consultationId}/timeline

    // PATCH /{consultationId}

    // POST /{consultationId}/close
