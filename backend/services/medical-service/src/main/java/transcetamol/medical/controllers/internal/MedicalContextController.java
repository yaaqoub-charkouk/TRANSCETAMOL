package transcetamol.medical.controllers.internal;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import transcetamol.medical.authorization.ConsultationAuthorizationService;
import transcetamol.medical.dto.allergy.AllergyResponse;
import transcetamol.medical.security.JwtRoleExtractor;
import transcetamol.medical.services.MedicalFolderService;

import java.util.List;
import java.util.UUID;

// added to handle full List data Retreival instead of paginated response for the RAG
@RestController
@RequestMapping("/api/medical/context")
@RequiredArgsConstructor
public class MedicalContextController {

    private final MedicalFolderService              medicalFolderService;
    private final ConsultationAuthorizationService  authorizationService;
    private final JwtRoleExtractor                  jwtRoleExtractor;


    @GetMapping("/me/allergies")
    public List<AllergyResponse> getMyAllergies(
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID patientId = UUID.fromString(jwt.getSubject());

        return medicalFolderService
                .getPatientAllergies(patientId, Pageable.unpaged())
                .getContent();
    }

    @GetMapping("/patients/{patientId}/allergies")
    public List<AllergyResponse> getMyAllergies(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID patientId
    ) {
        authorizeAccess(jwt, patientId);

        return medicalFolderService
                .getPatientAllergies(patientId, Pageable.unpaged())
                .getContent();
    }


    private void authorizeAccess(Jwt jwt, UUID patientId) {
        var role = jwtRoleExtractor.extractRole(jwt);
        UUID doctorId = UUID.fromString(jwt.getSubject());

        authorizationService.authorizeDoctorPatientDataAccess(
                doctorId,
                patientId,
                role
        );
    }
}