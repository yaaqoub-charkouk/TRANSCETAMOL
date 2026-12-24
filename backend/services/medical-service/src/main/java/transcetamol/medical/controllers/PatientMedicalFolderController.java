package transcetamol.medical.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import transcetamol.medical.authorization.ConsultationAuthorizationService;
import transcetamol.medical.dto.allergy.AllergyResponse;
import transcetamol.medical.dto.consultation.ConsultationResponse;
import transcetamol.medical.dto.medicalFolder.MedicalFolderOverviewResponse;
import transcetamol.medical.dto.medicalFolder.PatientMedicalFolderResponse;
import transcetamol.medical.dto.medicalReport.MedicalReportResponse;
import transcetamol.medical.dto.prescription.PrescriptionResponse;
import transcetamol.medical.dto.treatment.TreatmentResponse;
import transcetamol.medical.dto.vaccination.VaccinationResponse;
import transcetamol.medical.dto.vaccination.UpsertVaccinationRequest;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.security.JwtRoleExtractor;
import transcetamol.medical.services.MedicalFolderService;

import java.util.UUID;





// todo: check if tahalla check user identity at doctor-patient relatioship

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/patients/{patientId}/folder")
public class PatientMedicalFolderController { // it was : doctor medical folder controller

    private final MedicalFolderService              medicalFolderService;
    private final ConsultationAuthorizationService  authorizationService;
    private final JwtRoleExtractor                  jwtRoleExtractor;

    @GetMapping
    public PatientMedicalFolderResponse getPatientMedicalFolder(
            @PathVariable("patientId") UUID patientId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        authorizeAccess(jwt, patientId);

        return medicalFolderService.getPatientMedicalFolder(patientId);
    }

    @GetMapping("/overview")
    public MedicalFolderOverviewResponse getPatientOverview(
            @PathVariable("patientId") UUID patientId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID doctorId = authorizeAccess(jwt, patientId);

        return medicalFolderService.getPatientMedicalFolderOverview(patientId, doctorId);
    }

    @GetMapping("/allergies")
    public Page<AllergyResponse> getPatientAllergies(
            @PathVariable("patientId") UUID patientId,
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable
    ) {
        authorizeAccess(jwt, patientId);

        return medicalFolderService.getPatientAllergies(patientId, null, pageable);
    }

    @GetMapping("/consultations")
    public Page<ConsultationResponse> getPatientConsultations(
            @PathVariable("patientId") UUID patientId,
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable
    ) {
        UUID doctorId = authorizeAccess(jwt, patientId);

        return medicalFolderService.getPatientConsultations(patientId, doctorId, null, pageable);
    }

    @GetMapping("/prescriptions")
    public Page<PrescriptionResponse> getPatientPrescriptions(
            @PathVariable("patientId") UUID patientId,
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable
    ) {
        UUID doctorId = authorizeAccess(jwt, patientId);

        return medicalFolderService.getPatientPrescriptions(patientId, doctorId, pageable);
    }

    @GetMapping("/treatments")
    public Page<TreatmentResponse> getPatientTreatments(
            @PathVariable("patientId") UUID patientId,
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable
    ) {
        authorizeAccess(jwt, patientId);

        return medicalFolderService.getPatientTreatments(patientId, null, pageable);
    }

    @GetMapping("/vaccinations")
    public Page<VaccinationResponse> getPatientVaccinations(
            @PathVariable("patientId") UUID patientId,
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable
    ) {
        authorizeAccess(jwt, patientId);

        return medicalFolderService.getPatientVaccinations(patientId, pageable);
    }

    @PostMapping("/vaccinations")
    public ResponseEntity<VaccinationResponse> createVaccination(
            @PathVariable("patientId") UUID patientId,
            @Valid @RequestBody UpsertVaccinationRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        authorizeDoctor(jwt, patientId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(medicalFolderService.createVaccination(patientId, request));
    }

    @PutMapping("/vaccinations/{vaccinationId}")
    public ResponseEntity<VaccinationResponse> updateVaccination(
            @PathVariable("patientId") UUID patientId,
            @PathVariable("vaccinationId") UUID vaccinationId,
            @Valid @RequestBody UpsertVaccinationRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        authorizeDoctor(jwt, patientId);

        return ResponseEntity.ok(
                medicalFolderService.updateVaccination(patientId, vaccinationId, request)
        );
    }

    private void authorizeDoctor(
            Jwt jwt,
            UUID patientId
    ) {
        UUID doctorId = UUID.fromString(jwt.getSubject());
        var role = jwtRoleExtractor.extractRole(jwt);

        authorizationService.authorizeDoctorPatientDataAccess(
                doctorId,
                patientId,
                role
        );
    }

    @GetMapping("/reports")
    public Page<MedicalReportResponse> getPatientReports(
            @PathVariable("patientId") UUID patientId,
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable
    ) {
        authorizeAccess(jwt, patientId);

        return medicalFolderService.getPatientMedicalReports(patientId, pageable);
    }

    private UUID authorizeAccess(
            Jwt jwt,
            UUID patientId
    ) {
        var role = jwtRoleExtractor.extractRole(jwt);
        UUID callerId = UUID.fromString(
                jwt.getSubject()
        );

        switch (role) {
            case DOCTOR -> authorizationService.authorizeDoctorPatientDataAccess(
                    callerId,
                    patientId,
                    role
            );
            case PATIENT -> authorizationService.authorizeParentRead(
                    callerId,
                    patientId
            );
            default -> throw new AccessDeniedException(
                    "Access denied"
            );
        }
        return role == Role.DOCTOR ? callerId : null;
    }
}
