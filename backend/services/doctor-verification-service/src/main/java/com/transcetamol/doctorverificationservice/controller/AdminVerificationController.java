package com.transcetamol.doctorverificationservice.controller;

import com.transcetamol.doctorverificationservice.dto.request.ApproveVerificationApplicationRequest;
import com.transcetamol.doctorverificationservice.dto.request.ForceReleaseReviewRequest;
import com.transcetamol.doctorverificationservice.dto.request.ReinstateDoctorRequest;
import com.transcetamol.doctorverificationservice.dto.request.RejectVerificationApplicationRequest;
import com.transcetamol.doctorverificationservice.dto.request.RequestApplicationChangesRequest;
import com.transcetamol.doctorverificationservice.dto.request.ReviewVerificationDocumentRequest;
import com.transcetamol.doctorverificationservice.dto.request.RevokeDoctorRequest;
import com.transcetamol.doctorverificationservice.dto.request.SuspendDoctorRequest;
import com.transcetamol.doctorverificationservice.dto.response.DoctorVerificationResponse;
import com.transcetamol.doctorverificationservice.dto.response.PageResponse;
import com.transcetamol.doctorverificationservice.dto.response.VerificationApplicationDetailResponse;
import com.transcetamol.doctorverificationservice.dto.response.VerificationApplicationSummaryResponse;
import com.transcetamol.doctorverificationservice.models.VerificationApplication;
import com.transcetamol.doctorverificationservice.models.enums.ProfessionalCategory;
import com.transcetamol.doctorverificationservice.models.enums.VerificationApplicationStatus;
import com.transcetamol.doctorverificationservice.service.AdminVerificationService;
import com.transcetamol.doctorverificationservice.service.VerificationQueryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/doctor-verifications/admin")
public class AdminVerificationController {

    private final AdminVerificationService adminService;
    private final VerificationQueryService queryService;
    private final ActorGuard actorGuard;

    public AdminVerificationController(AdminVerificationService adminService,
                                       VerificationQueryService queryService,
                                       ActorGuard actorGuard) {
        this.adminService = adminService;
        this.queryService = queryService;
        this.actorGuard = actorGuard;
    }

    @GetMapping("/applications")
    public ResponseEntity<PageResponse<VerificationApplicationSummaryResponse>> reviewQueue(
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestParam(required = false) VerificationApplicationStatus status,
            @RequestParam(required = false) ProfessionalCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String dir) {
        actorGuard.requireRole(role, "ADMIN");
        Page<VerificationApplication> pageResult =
                adminService.reviewQueuePage(status, category, page, size, sort, dir);
        return ResponseEntity.ok(PageResponse.of(pageResult, queryService.summarize(pageResult.getContent())));
    }

    @GetMapping("/applications/{applicationId}")
    public ResponseEntity<VerificationApplicationDetailResponse> getApplicationDetail(
            @PathVariable UUID applicationId,
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        actorGuard.requireRole(role, "ADMIN");
        return ResponseEntity.ok(queryService.getAdminDetail(applicationId, adminUserId));
    }

    @PostMapping("/applications/{applicationId}/start-review")
    public ResponseEntity<Void> startReview(
            @PathVariable UUID applicationId,
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        actorGuard.requireRole(role, "ADMIN");
        adminService.startReview(applicationId, adminUserId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/applications/{applicationId}/release-review")
    public ResponseEntity<Void> releaseReview(
            @PathVariable UUID applicationId,
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        actorGuard.requireRole(role, "ADMIN");
        adminService.releaseReview(applicationId, adminUserId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/applications/{applicationId}/force-release-review")
    public ResponseEntity<Void> forceReleaseReview(
            @PathVariable UUID applicationId,
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody ForceReleaseReviewRequest request) {
        actorGuard.requireRole(role, "ADMIN");
        adminService.forceReleaseReview(applicationId, adminUserId, request);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/applications/{applicationId}/documents/{documentId}/review")
    public ResponseEntity<Void> reviewDocument(
            @PathVariable UUID applicationId,
            @PathVariable UUID documentId,
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody ReviewVerificationDocumentRequest request) {
        actorGuard.requireRole(role, "ADMIN");
        adminService.reviewDocument(applicationId, documentId, adminUserId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/applications/{applicationId}/request-changes")
    public ResponseEntity<UUID> requestChanges(
            @PathVariable UUID applicationId,
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody RequestApplicationChangesRequest request) {
        actorGuard.requireRole(role, "ADMIN");
        UUID newDraftId = adminService.requestChanges(applicationId, adminUserId, request);
        return ResponseEntity.status(201)
                .location(URI.create("/api/doctor-verifications/applications/" + newDraftId))
                .body(newDraftId);
    }

    @PostMapping("/applications/{applicationId}/approve")
    public ResponseEntity<Void> approve(
            @PathVariable UUID applicationId,
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody(required = false) ApproveVerificationApplicationRequest request) {
        actorGuard.requireRole(role, "ADMIN");
        ApproveVerificationApplicationRequest effective =
                request == null ? new ApproveVerificationApplicationRequest() : request;
        adminService.approve(applicationId, adminUserId, effective);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/applications/{applicationId}/reject")
    public ResponseEntity<Void> reject(
            @PathVariable UUID applicationId,
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody RejectVerificationApplicationRequest request) {
        actorGuard.requireRole(role, "ADMIN");
        adminService.reject(applicationId, adminUserId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/doctors/{doctorUserId}")
    public ResponseEntity<DoctorVerificationResponse> getDoctorStatus(
            @PathVariable UUID doctorUserId,
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        actorGuard.requireRole(role, "ADMIN");
        return ResponseEntity.ok(adminService.getDoctorStatus(doctorUserId));
    }

    @PostMapping("/doctors/{doctorUserId}/suspend")
    public ResponseEntity<Void> suspend(
            @PathVariable UUID doctorUserId,
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody SuspendDoctorRequest request) {
        actorGuard.requireRole(role, "ADMIN");
        adminService.suspend(doctorUserId, adminUserId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/doctors/{doctorUserId}/reinstate")
    public ResponseEntity<Void> reinstate(
            @PathVariable UUID doctorUserId,
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody ReinstateDoctorRequest request) {
        actorGuard.requireRole(role, "ADMIN");
        adminService.reinstate(doctorUserId, adminUserId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/doctors/{doctorUserId}/revoke")
    public ResponseEntity<Void> revoke(
            @PathVariable UUID doctorUserId,
            @RequestHeader("X-User-Id") UUID adminUserId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody RevokeDoctorRequest request) {
        actorGuard.requireRole(role, "ADMIN");
        adminService.revoke(doctorUserId, adminUserId, request);
        return ResponseEntity.ok().build();
    }
}