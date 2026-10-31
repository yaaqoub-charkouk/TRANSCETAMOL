package transcetamol.medical.controllers.internal;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import transcetamol.medical.authorization.ConsultationAuthorizationService;
import transcetamol.medical.dto.allergy.AllergyResponse;
import transcetamol.medical.enums.AllergyClinicalStatus;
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
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(name = "status", required = false) AllergyClinicalStatus status,
            @RequestParam(name = "limit", required = false) Integer limit
    ) {
        UUID patientId = UUID.fromString(jwt.getSubject());

        if (limit != null && limit < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Limit must be greater than zero"
            );
        }

        Sort sort = Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("id")
        );
        Pageable pageable = limit == null
                ? Pageable.unpaged(sort)
                : PageRequest.of(0, limit, sort);

        return medicalFolderService
                .getPatientAllergies(patientId, status, pageable)
                .getContent();
    }

    @GetMapping("/patients/{patientId}/allergies")
    public List<AllergyResponse> getPatientAllergies(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "status", required = false) AllergyClinicalStatus status,
            @RequestParam(name = "limit", required = false) Integer limit
    ) {
        authorizeAccess(jwt, patientId);

        if (limit != null && limit < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Limit must be greater than zero"
            );
        }

        Sort sort = Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("id")
        );
        Pageable pageable = limit == null
                ? Pageable.unpaged(sort)
                : PageRequest.of(0, limit, sort);

        return medicalFolderService
                .getPatientAllergies(patientId, status, pageable)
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