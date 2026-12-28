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
import com.transcetamol.doctorverificationservice.service.AdminActivityService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.transcetamol.doctorverificationservice.dto.response.VerificationDashboard;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/doctor-verifications/admin")
public class AdminVerificationController {

    private final AdminActivityService activityService;
    private final AdminVerificationService adminService;
    private final VerificationQueryService queryService;

    public AdminVerificationController(AdminVerificationService adminService,
                                       VerificationQueryService queryService,
                                       AdminActivityService activityService) {
        this.activityService = activityService;
        this.adminService = adminService;
        this.queryService = queryService;
    }

    @GetMapping("/activity")
    public AdminActivityService.ActivityPage activity(
            @RequestParam(defaultValue = "0") int page) {
        return activityService.activity(page);
    }

    @GetMapping("/dashboard")
    public VerificationDashboard dashboard() {
        return queryService.dashboard();
    }

    @GetMapping("/applications")
    public ResponseEntity<PageResponse<VerificationApplicationSummaryResponse>> reviewQueue(
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId,
            @RequestParam(required = false) VerificationApplicationStatus status,
            @RequestParam(required = false) ProfessionalCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String dir) {
        Page<VerificationApplication> pageResult =
                adminService.reviewQueuePage(status, category, page, size, sort, dir);
        return ResponseEntity.ok(PageResponse.of(pageResult, queryService.summarize(pageResult.getContent())));
    }

    @GetMapping("/applications/{applicationId}")
    public ResponseEntity<VerificationApplicationDetailResponse> getApplicationDetail(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId) {
        return ResponseEntity.ok(queryService.getAdminDetail(applicationId, adminUserId));
    }

    @PostMapping("/applications/{applicationId}/start-review")
    public ResponseEntity<Void> startReview(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId) {
        adminService.startReview(applicationId, adminUserId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/applications/{applicationId}/release-review")
    public ResponseEntity<Void> releaseReview(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId) {
        adminService.releaseReview(applicationId, adminUserId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/applications/{applicationId}/force-release-review")
    public ResponseEntity<Void> forceReleaseReview(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId,
            @Valid @RequestBody ForceReleaseReviewRequest request) {
        adminService.forceReleaseReview(applicationId, adminUserId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/applications/{applicationId}/documents/{documentId}/content")
    public void evidence(@PathVariable UUID applicationId, @PathVariable UUID documentId,
                         jakarta.servlet.http.HttpServletResponse response) {
        adminService.streamEvidence(applicationId, documentId, response);
    }

    @PatchMapping("/applications/{applicationId}/documents/{documentId}/review")
    public ResponseEntity<Void> reviewDocument(
            @PathVariable UUID applicationId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId,
            @Valid @RequestBody ReviewVerificationDocumentRequest request) {
        adminService.reviewDocument(applicationId, documentId, adminUserId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/applications/{applicationId}/request-changes")
    public ResponseEntity<UUID> requestChanges(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId,
            @Valid @RequestBody RequestApplicationChangesRequest request) {
        UUID newDraftId = adminService.requestChanges(applicationId, adminUserId, request);
        return ResponseEntity.status(201)
                .location(URI.create("/api/doctor-verifications/applications/" + newDraftId))
                .body(newDraftId);
    }

    @PostMapping("/applications/{applicationId}/approve")
    public ResponseEntity<Void> approve(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId,
            @Valid @RequestBody(required = false) ApproveVerificationApplicationRequest request) {
        ApproveVerificationApplicationRequest effective =
                request == null ? new ApproveVerificationApplicationRequest() : request;
        adminService.approve(applicationId, adminUserId, effective);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/applications/{applicationId}/reject")
    public ResponseEntity<Void> reject(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId,
            @Valid @RequestBody RejectVerificationApplicationRequest request) {
        adminService.reject(applicationId, adminUserId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/doctors/{doctorUserId}")
    public ResponseEntity<DoctorVerificationResponse> getDoctorStatus(
            @PathVariable UUID doctorUserId,
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId) {
        return ResponseEntity.ok(adminService.getDoctorStatus(doctorUserId));
    }

    @PostMapping("/doctors/{doctorUserId}/suspend")
    public ResponseEntity<Void> suspend(
            @PathVariable UUID doctorUserId,
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId,
            @Valid @RequestBody SuspendDoctorRequest request) {
        adminService.suspend(doctorUserId, adminUserId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/doctors/{doctorUserId}/reinstate")
    public ResponseEntity<Void> reinstate(
            @PathVariable UUID doctorUserId,
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId,
            @Valid @RequestBody ReinstateDoctorRequest request) {
        adminService.reinstate(doctorUserId, adminUserId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/doctors/{doctorUserId}/revoke")
    public ResponseEntity<Void> revoke(
            @PathVariable UUID doctorUserId,
            @AuthenticationPrincipal(expression = "T(java.util.UUID).fromString(subject)") UUID adminUserId,
            @Valid @RequestBody RevokeDoctorRequest request) {
        adminService.revoke(doctorUserId, adminUserId, request);
        return ResponseEntity.ok().build();
    }
}