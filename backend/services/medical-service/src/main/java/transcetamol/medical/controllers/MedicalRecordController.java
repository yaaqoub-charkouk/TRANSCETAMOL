package transcetamol.medical.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import transcetamol.medical.dto.allergy.AllergyResponse;
import transcetamol.medical.dto.prescription.PrescriptionDetailsResponse;
import transcetamol.medical.dto.treatment.TreatmentResponse;
import transcetamol.medical.dto.vaccination.VaccinationResponse;
import transcetamol.medical.dto.medicalReport.MedicalReportResponse;
import transcetamol.medical.security.JwtRoleExtractor;
import transcetamol.medical.services.MedicalRecordService;

import java.util.UUID;

@RestController
@RequestMapping("/api/medical")
@RequiredArgsConstructor
public class MedicalRecordController {

    private final MedicalRecordService  medicalRecordService;
    private final JwtRoleExtractor      jwtRoleExtractor;


    @GetMapping("/allergies/{id}")
    public AllergyResponse getAllergy(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {

        var role = jwtRoleExtractor.extractRole(jwt);

        return medicalRecordService.getAllergy(id, UUID.fromString(jwt.getSubject()), role);
    }

    @GetMapping("/prescriptions/{id}")
    public PrescriptionDetailsResponse getPrescription(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {

        var role = jwtRoleExtractor.extractRole(jwt);

        return medicalRecordService.getPrescription(id, UUID.fromString(jwt.getSubject()), role);
    }

    @GetMapping("/treatments/{id}")
    public TreatmentResponse getTreatment(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {

        var role = jwtRoleExtractor.extractRole(jwt);

        return medicalRecordService.getTreatment(id, UUID.fromString(jwt.getSubject()), role);
    }

    @GetMapping("/vaccinations/{id}")
    public VaccinationResponse getVaccination(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {

        var role = jwtRoleExtractor.extractRole(jwt);

        return medicalRecordService.getVaccination(id, UUID.fromString(jwt.getSubject()), role);
    }

    @GetMapping("/reports/{id}")
    public MedicalReportResponse getMedicalReport(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {

        var role = jwtRoleExtractor.extractRole(jwt);

        return medicalRecordService.getMedicalReport(id, UUID.fromString(jwt.getSubject()), role);
    }
}
