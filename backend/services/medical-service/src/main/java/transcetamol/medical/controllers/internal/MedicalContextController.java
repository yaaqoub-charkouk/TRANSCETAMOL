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

import transcetamol.medical.dto.consultation.ConsultationResponse;
import transcetamol.medical.dto.prescription.PrescriptionResponse;
import transcetamol.medical.dto.treatment.TreatmentResponse;
import transcetamol.medical.dto.vaccination.VaccinationResponse;
import transcetamol.medical.dto.medicalReport.MedicalReportResponse;
import transcetamol.medical.dto.medicalFolder.PatientMedicalFolderResponse;
import transcetamol.medical.dto.medicalFolder.MedicalFolderOverviewResponse;
import transcetamol.medical.enums.ConsultationStatus;
import transcetamol.medical.enums.TreatmentStatus;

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


    @GetMapping("/me/consultations")
    public List<ConsultationResponse> getMyConsultations(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(name = "status", required = false) ConsultationStatus status,
            @RequestParam(name = "limit", required = false) Integer limit
    ) {
        UUID patientId = UUID.fromString(jwt.getSubject());
        return medicalFolderService.getPatientConsultations(patientId, status, contextPage(limit, "startedAt")).getContent();
    }

    @GetMapping("/patients/{patientId}/consultations")
    public List<ConsultationResponse> getPatientConsultations(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "status", required = false) ConsultationStatus status,
            @RequestParam(name = "limit", required = false) Integer limit
    ) {
        UUID doctorId = authorizeAccess(jwt, patientId);
        return medicalFolderService.getPatientConsultations(
                patientId,
                doctorId,
                status,
                contextPage(limit, "startedAt")
        ).getContent();
    }

    @GetMapping("/me/prescriptions")
    public List<PrescriptionResponse> getMyPrescriptions(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(name = "limit", required = false) Integer limit
    ) {
        UUID patientId = UUID.fromString(jwt.getSubject());
        return medicalFolderService.getPatientPrescriptions(patientId, contextPage(limit, "createdAt")).getContent();
    }

    @GetMapping("/patients/{patientId}/prescriptions")
    public List<PrescriptionResponse> getPatientPrescriptions(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "limit", required = false) Integer limit
    ) {
        UUID doctorId = authorizeAccess(jwt, patientId);
        return medicalFolderService.getPatientPrescriptions(
                patientId,
                doctorId,
                contextPage(limit, "createdAt")
        ).getContent();
    }

    @GetMapping("/me/treatments")
    public List<TreatmentResponse> getMyTreatments(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(name = "status", required = false) TreatmentStatus status,
            @RequestParam(name = "limit", required = false) Integer limit
    ) {
        UUID patientId = UUID.fromString(jwt.getSubject());
        return medicalFolderService.getPatientTreatments(patientId, status, contextPage(limit, "createdAt")).getContent();
    }

    @GetMapping("/patients/{patientId}/treatments")
    public List<TreatmentResponse> getPatientTreatments(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "status", required = false) TreatmentStatus status,
            @RequestParam(name = "limit", required = false) Integer limit
    ) {
        authorizeAccess(jwt, patientId);
        return medicalFolderService.getPatientTreatments(patientId, status, contextPage(limit, "createdAt")).getContent();
    }

    @GetMapping("/me/vaccinations")
    public List<VaccinationResponse> getMyVaccinations(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(name = "limit", required = false) Integer limit
    ) {
        UUID patientId = UUID.fromString(jwt.getSubject());
        return medicalFolderService.getPatientVaccinations(patientId, contextPage(limit, "createdAt")).getContent();
    }

    @GetMapping("/patients/{patientId}/vaccinations")
    public List<VaccinationResponse> getPatientVaccinations(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "limit", required = false) Integer limit
    ) {
        authorizeAccess(jwt, patientId);
        return medicalFolderService.getPatientVaccinations(patientId, contextPage(limit, "createdAt")).getContent();
    }

    @GetMapping("/me/reports")
    public List<MedicalReportResponse> getMyReports(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(name = "limit", required = false) Integer limit
    ) {
        UUID patientId = UUID.fromString(jwt.getSubject());
        return medicalFolderService.getPatientMedicalReports(patientId, contextPage(limit, "createdAt")).getContent();
    }

    @GetMapping("/patients/{patientId}/reports")
    public List<MedicalReportResponse> getPatientReports(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "limit", required = false) Integer limit
    ) {
        authorizeAccess(jwt, patientId);
        return medicalFolderService.getPatientMedicalReports(patientId, contextPage(limit, "createdAt")).getContent();
    }

    @GetMapping("/me/folder")
    public PatientMedicalFolderResponse getMyMedicalFolder(
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID patientId = UUID.fromString(jwt.getSubject());
        return medicalFolderService.getPatientMedicalFolder(patientId);
    }

    @GetMapping("/patients/{patientId}/folder")
    public PatientMedicalFolderResponse getPatientMedicalFolder(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("patientId") UUID patientId
    ) {
        authorizeAccess(jwt, patientId);
        return medicalFolderService.getPatientMedicalFolder(patientId);
    }

    @GetMapping("/me/overview")
    public MedicalFolderOverviewResponse getMyOverview(
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID patientId = UUID.fromString(jwt.getSubject());
        return medicalFolderService.getPatientMedicalFolderOverview(patientId);
    }

    @GetMapping("/patients/{patientId}/overview")
    public MedicalFolderOverviewResponse getPatientOverview(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("patientId") UUID patientId
    ) {
        UUID doctorId = authorizeAccess(jwt, patientId);
        return medicalFolderService.getPatientMedicalFolderOverview(patientId, doctorId);
    }

    private Pageable contextPage(Integer limit, String dateField) {
        if (limit != null && limit < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Limit must be greater than zero");
        }
        Sort sort = Sort.by(Sort.Order.desc(dateField), Sort.Order.desc("id"));
        return limit == null ? Pageable.unpaged(sort) : PageRequest.of(0, limit, sort);
    }

    private UUID authorizeAccess(Jwt jwt, UUID patientId) {
        var role = jwtRoleExtractor.extractRole(jwt);
        UUID doctorId = UUID.fromString(jwt.getSubject());

        authorizationService.authorizeDoctorPatientDataAccess(
                doctorId,
                patientId,
                role
        );
        return doctorId;
    }
}
