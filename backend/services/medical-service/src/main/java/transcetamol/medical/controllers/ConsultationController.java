package transcetamol.medical.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import transcetamol.medical.dto.allergy.AllergyResponse;
import transcetamol.medical.dto.consultation.*;
import transcetamol.medical.dto.diagnosis.DiagnosisResponse;
import transcetamol.medical.enums.ConsultationMode;
import transcetamol.medical.enums.ConsultationStatus;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.models.Diagnosis;
import transcetamol.medical.security.JwtRoleExtractor;
import transcetamol.medical.services.ConsultationService;

import java.time.LocalDateTime;
import java.util.*;

//This is a sensible UI sequence. The backend does not enforce every step in this order. Once the consultation exists, assessment, diagnoses, complaint, and note can be saved independently.
//The actual enforced dependencies are:
//        - A medical folder must already exist before starting.
//        - A patient cannot already have an open consultation.
//        - A prescription must exist before adding items.
//        - Items can only change while the prescription is DRAFT.
//        - Closing requires a nonblank chief complaint and an assessment record.
//        - Diagnosis, prescription, and doctor note are currently optional for closing.

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/consultations")
public class ConsultationController {

    private final ConsultationService   consultationService;
    private final JwtRoleExtractor      jwtRoleExtractor;

    @GetMapping("/me")
    public Page<DoctorConsultationResponse> getMyConsultations(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ConsultationStatus status,
            @RequestParam(required = false) ConsultationMode mode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 10, sort = {"startedAt", "id"}, direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        if (jwtRoleExtractor.extractRole(jwt) != Role.DOCTOR) {
            throw new AccessDeniedException("Doctor role required");
        }

        UUID doctorId = UUID.fromString(jwt.getSubject());
        return consultationService.getDoctorConsultations(
                doctorId, search, status, mode, from, to, pageable
        );
    }

    // GET /{consultationId}
    @GetMapping("/{consultationId}")
    public ConsultationDetailsResponse getConsultation( // tested : it works
            @PathVariable UUID consultationId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(
                jwt.getSubject()
        );

        // get the user role :


        Role role = jwtRoleExtractor.extractRole(jwt);
        // role is inside : "realm_access": {
        //    "roles": [
        //      "default-roles-ft_transcetamol",
        //      "offline_access",
        //      "uma_authorization",
        //      "DOCTOR"
        //    ]
        //  },

        return consultationService.getConsultationDetails(
                consultationId,
                userId,
                role
        );
    }

    @PostMapping
    public ResponseEntity<StartConsultationResponse> startConsultation( // tested : it works
            @Valid @RequestBody StartConsultationRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID userId = UUID.fromString(
                jwt.getSubject()
        );


        Role role = jwtRoleExtractor.extractRole(jwt);


        StartConsultationResponse response =
                consultationService.startConsultation(
                        request,
                        userId,
                        role,
                        "Bearer " + jwt.getTokenValue()
                );
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PatchMapping("/{consultationId}/chief-complaint")
    public ResponseEntity<UpdateChiefComplaintResponse> updateChiefComplaint(  // tested : it works
            @PathVariable UUID consultationId,
            @Valid @RequestBody UpdateChiefComplaintRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getSubject()
        );

        
        Role role = jwtRoleExtractor.extractRole(jwt);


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
    public  ResponseEntity<ClinicalAssessmentResponse> updateClinicalAssessment(  // tested : it works
            @PathVariable   UUID    consultationId,
            @RequestBody    ClinicalAssessmentRequest   request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getSubject()
        );

        Role role = jwtRoleExtractor.extractRole(jwt);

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
    public ResponseEntity<CreateDiagnosisResponse> createDiagnosis( // tested : it works
            @PathVariable   UUID    consultationId,
            @Valid @RequestBody    CreateDiagnosisRequest  request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getSubject()
        );

        Role role = jwtRoleExtractor.extractRole(jwt);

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
    public ResponseEntity<Void> deleteDiagnosis( // tested : it works
            @PathVariable UUID consultationId,
            @PathVariable UUID diagnosisId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getSubject()
        );

        Role role = jwtRoleExtractor.extractRole(jwt);

        consultationService.deleteDiagnosis(
                consultationId,
                diagnosisId,
                doctorId,
                role
        );

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{consultationId}/diagnoses/{diagnosisId}")
    public ResponseEntity<CreateDiagnosisResponse> updateDiagnosis( // tested : it works
            @PathVariable UUID consultationId,
            @PathVariable UUID diagnosisId,
            @RequestBody UpdateDiagnosisRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId =
                UUID.fromString(jwt.getSubject());

        Role role = jwtRoleExtractor.extractRole(jwt);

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
    public ResponseEntity<CreatePrescriptionResponse> createPrescription( // tested : it works
            @PathVariable UUID consultationId,
            @RequestBody CreatePrescriptionRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getSubject()
        );

        Role role = jwtRoleExtractor.extractRole(jwt);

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

    @PatchMapping("/{consultationId}/prescription")
    public ResponseEntity<CreatePrescriptionResponse> updatePrescription(
            @PathVariable UUID consultationId,
            @RequestBody UpdatePrescriptionRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID doctorId = UUID.fromString(jwt.getSubject());
        Role role = jwtRoleExtractor.extractRole(jwt);

        CreatePrescriptionResponse response =
                consultationService.updatePrescription(
                        consultationId, request, doctorId, role
                );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{consultationId}/prescription")
    public ResponseEntity<Void> deletePrescription(
            @PathVariable UUID consultationId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID doctorId = UUID.fromString(jwt.getSubject());
        Role role = jwtRoleExtractor.extractRole(jwt);

        consultationService.deletePrescription(consultationId, doctorId, role);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{consultationId}/prescription/items")
    public ResponseEntity<CreatePrescriptionItemResponse> createPrescriptionItem( // tested : it works
            @PathVariable UUID consultationId,
            @Valid @RequestBody CreatePrescriptionItemRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getSubject()
        );

        Role role = jwtRoleExtractor.extractRole(jwt);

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

    @DeleteMapping("/{consultationId}/prescription/items/{itemId}")
    public ResponseEntity<Void> deletePrescriptionItem( // tested : it works
            @PathVariable UUID consultationId,
            @PathVariable UUID itemId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getSubject()
        );

        Role role = jwtRoleExtractor.extractRole(jwt);

        consultationService.deletePrescriptionItem(
                consultationId,
                itemId,
                doctorId,
                role
        );

        return ResponseEntity.noContent().build();
    }


    @PatchMapping("/{consultationId}/prescription/items/{itemId}")
    public ResponseEntity<UpdatePrescriptionItemResponse> updatePrescriptionItem( // tested : it works
            @PathVariable UUID consultationId,
            @PathVariable UUID itemId,
            @Valid @RequestBody UpdatePrescriptionItemRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getSubject()
        );

        Role role = jwtRoleExtractor.extractRole(jwt);

        UpdatePrescriptionItemResponse response =
                consultationService.updatePrescriptionItem(
                        consultationId,
                        itemId,
                        request,
                        doctorId,
                        role
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{consultationId}/prescription/finalize")
    public ResponseEntity<CreatePrescriptionResponse> finalizePrescription( // tested : it works
            @PathVariable UUID consultationId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getSubject()
        );

        Role role = jwtRoleExtractor.extractRole(jwt);

        CreatePrescriptionResponse response =
                consultationService.finalizePrescription(
                        consultationId,
                        doctorId,
                        role
                );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{consultationId}/note")
    public ResponseEntity<DoctorNoteResponse> updateDoctorNote( // tested : it works
            @PathVariable UUID consultationId,
            @RequestBody DoctorNoteRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getSubject()
        );

        Role role = jwtRoleExtractor.extractRole(jwt);

        DoctorNoteResponse response =
                consultationService.updateDoctorNote(
                        consultationId,
                        request,
                        doctorId,
                        role
                );

        return ResponseEntity.ok(response);
    }


    @PostMapping("/{consultationId}/allergies")
    public ResponseEntity<AllergyResponse> createAllergy(
            @PathVariable("consultationId") UUID consultationId,
            @Valid @RequestBody CreateAllergyRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID doctorId = UUID.fromString(jwt.getSubject());

        Role role = jwtRoleExtractor.extractRole(jwt);

        AllergyResponse response =
                consultationService.createAllergy(
                        consultationId,
                        request,
                        doctorId,
                        role
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @PostMapping("/{consultationId}/close")
    public ResponseEntity<Void> closeConsultation( // tested : it works
            @PathVariable UUID consultationId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID doctorId = UUID.fromString(
                jwt.getSubject()
        );

        Role role = jwtRoleExtractor.extractRole(jwt);

        consultationService.closeConsultation(
                consultationId,
                doctorId,
                role
        );

        return ResponseEntity.noContent().build();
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
