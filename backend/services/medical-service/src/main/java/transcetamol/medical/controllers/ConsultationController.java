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
import transcetamol.medical.dto.diagnosis.DiagnosisResponse;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.models.Diagnosis;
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

    @PutMapping("/{consultationId}/assessment") // MR FRONTEND : you have to send the whole assessment each time even if the request is PUT !!!
    public  ResponseEntity<ClinicalAssessmentResponse> updateClinicalAssessment(
            @PathVariable   UUID    consultationId,
            @RequestBody    ClinicalAssessmentRequest   request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getClaimAsString("userId")
        );

        Role role = Role.valueOf(
                jwt.getClaimAsString("role").toUpperCase(Locale.ROOT)
        );

        ClinicalAssessmentResponse  response =
                consultationService.updateClinicalAssessment(
                        consultationId,
                        request,
                        doctorId,
                        role
                );

        return ResponseEntity.ok(response);
    }


    @PostMapping("/{consultationId}/diagnoses")
    public ResponseEntity<CreateDiagnosisResponse> createDiagnosis(
            @PathVariable   UUID    consultationId,
            @Valid @RequestBody    CreateDiagnosisRequest  request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getClaimAsString("userId")
        );

        Role role = Role.valueOf(
                jwt.getClaimAsString("role").toUpperCase(Locale.ROOT)
        );

        CreateDiagnosisResponse   createDiagnosisResponse =
                consultationService.createDiagnosis(
                        consultationId,
                        request,
                        doctorId,
                        role
                );

        return ResponseEntity
                .status(HttpStatus.CREATED) // 201
                .body(createDiagnosisResponse);
    }

    @DeleteMapping("/{consultationId}/diagnoses/{diagnosisId}")
    public ResponseEntity<Void> deleteDiagnosis(
            @PathVariable UUID consultationId,
            @PathVariable UUID diagnosisId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getClaimAsString("userId")
        );

        Role role = Role.valueOf(
                jwt.getClaimAsString("role").toUpperCase(Locale.ROOT)
        );

        consultationService.deleteDiagnosis(
                consultationId,
                diagnosisId,
                doctorId,
                role
        );

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{consultationId}/diagnoses/{diagnosisId}")
    public ResponseEntity<CreateDiagnosisResponse> updateDiagnosis(
            @PathVariable UUID consultationId,
            @PathVariable UUID diagnosisId,
            @RequestBody UpdateDiagnosisRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId =
                UUID.fromString(jwt.getClaimAsString("userId"));

        Role role = Role.valueOf(
                jwt.getClaimAsString("role").toUpperCase(Locale.ROOT)
        );

        return ResponseEntity.ok(
                consultationService.updateDiagnosis(
                        consultationId,
                        diagnosisId,
                        request,
                        doctorId,
                        role
                )
        );
    }


    @PostMapping("/{consultationId}/prescription")
    public ResponseEntity<CreatePrescriptionResponse> createPrescription(
            @PathVariable UUID consultationId,
            @RequestBody CreatePrescriptionRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getClaimAsString("userId")
        );

        Role role = Role.valueOf(
                jwt.getClaimAsString("role").toUpperCase(Locale.ROOT)
        );

        CreatePrescriptionResponse response =
                consultationService.createPrescription(
                        consultationId,
                        request,
                        doctorId,
                        role
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/{consultationId}/prescription/items")
    public ResponseEntity<CreatePrescriptionItemResponse> createPrescriptionItem(
            @PathVariable UUID consultationId,
            @Valid @RequestBody CreatePrescriptionItemRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getClaimAsString("userId")
        );

        Role role = Role.valueOf(
                jwt.getClaimAsString("role").toUpperCase(Locale.ROOT)
        );

        CreatePrescriptionItemResponse response =
                consultationService.createPrescriptionItem(
                        consultationId,
                        request,
                        doctorId,
                        role
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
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
