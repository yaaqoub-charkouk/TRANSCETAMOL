package com.transcetamol.doctorverificationservice.controller;

import com.transcetamol.doctorverificationservice.dto.request.AddVerificationDocumentRequest;
import com.transcetamol.doctorverificationservice.dto.request.CreateVerificationApplicationRequest;
import com.transcetamol.doctorverificationservice.dto.request.SubmitVerificationApplicationRequest;
import com.transcetamol.doctorverificationservice.dto.request.UpdateVerificationApplicationRequest;
import com.transcetamol.doctorverificationservice.dto.request.WithdrawApplicationRequest;
import com.transcetamol.doctorverificationservice.dto.response.MyDoctorVerificationResponse;
import com.transcetamol.doctorverificationservice.dto.response.PageResponse;
import com.transcetamol.doctorverificationservice.dto.response.VerificationApplicationDetailResponse;
import com.transcetamol.doctorverificationservice.dto.response.VerificationApplicationSummaryResponse;
import com.transcetamol.doctorverificationservice.dto.response.VerificationDocumentResponse;
import com.transcetamol.doctorverificationservice.service.ApplicantVerificationService;
import com.transcetamol.doctorverificationservice.service.VerificationQueryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/doctor-verifications")
public class ApplicantVerificationController {

    private final ApplicantVerificationService applicantService;
    private final VerificationQueryService queryService;
    private final ActorGuard actorGuard;

    public ApplicantVerificationController(ApplicantVerificationService applicantService,
                                           VerificationQueryService queryService,
                                           ActorGuard actorGuard) {
        this.applicantService = applicantService;
        this.queryService = queryService;
        this.actorGuard = actorGuard;
    }

    @GetMapping("/me")
    public ResponseEntity<MyDoctorVerificationResponse> myStatus(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        actorGuard.requireRole(role, "DOCTOR_APPLICANT");
        return ResponseEntity.ok(queryService.myDoctorVerification(userId));
    }

    @GetMapping("/me/cases")
    public ResponseEntity<PageResponse<VerificationApplicationSummaryResponse>> myCases(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        actorGuard.requireRole(role, "DOCTOR_APPLICANT");
        return ResponseEntity.ok(queryService.myCases(userId, page, size));
    }

    @PostMapping("/applications")
    public ResponseEntity<UUID> createApplication(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody CreateVerificationApplicationRequest request) {
        actorGuard.requireRole(role, "DOCTOR_APPLICANT");
        UUID applicationId = applicantService.createApplication(userId, request);
        return ResponseEntity.created(URI.create("/api/doctor-verifications/applications/" + applicationId))
                .body(applicationId);
    }

    @GetMapping("/applications/{applicationId}")
    public ResponseEntity<VerificationApplicationDetailResponse> getApplication(
            @PathVariable UUID applicationId,
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        actorGuard.requireRole(role, "DOCTOR_APPLICANT");
        return ResponseEntity.ok(queryService.getApplicantDetail(applicationId, userId));
    }

    @PatchMapping("/applications/{applicationId}")
    public ResponseEntity<Void> updateDraft(
            @PathVariable UUID applicationId,
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody UpdateVerificationApplicationRequest request) {
        actorGuard.requireRole(role, "DOCTOR_APPLICANT");
        applicantService.updateDraft(applicationId, userId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/applications/{applicationId}/documents")
    public ResponseEntity<VerificationDocumentResponse> addDocument(
            @PathVariable UUID applicationId,
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody AddVerificationDocumentRequest request) {
        actorGuard.requireRole(role, "DOCTOR_APPLICANT");
        VerificationDocumentResponse document = applicantService.addDocument(applicationId, userId, request);
        return ResponseEntity.status(201)
                .body(document);
    }

    @DeleteMapping("/applications/{applicationId}/documents/{documentId}")
    public ResponseEntity<Void> removeDocument(
            @PathVariable UUID applicationId,
            @PathVariable UUID documentId,
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        actorGuard.requireRole(role, "DOCTOR_APPLICANT");
        applicantService.removeDocument(applicationId, documentId, userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/applications/{applicationId}/submit")
    public ResponseEntity<Void> submit(
            @PathVariable UUID applicationId,
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody SubmitVerificationApplicationRequest request) {
        actorGuard.requireRole(role, "DOCTOR_APPLICANT");
        applicantService.submit(applicationId, userId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/applications/{applicationId}/withdraw")
    public ResponseEntity<Void> withdraw(
            @PathVariable UUID applicationId,
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody(required = false) WithdrawApplicationRequest request) {
        actorGuard.requireRole(role, "DOCTOR_APPLICANT");
        WithdrawApplicationRequest effective = request == null ? new WithdrawApplicationRequest() : request;
        applicantService.withdraw(applicationId, userId, effective);
        return ResponseEntity.ok().build();
    }
}