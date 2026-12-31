package com.transcetamol.doctorverificationservice.service;

import com.transcetamol.doctorverificationservice.client.FileServiceClient;
import com.transcetamol.doctorverificationservice.dto.external.DoctorProfileSnapshot;
import com.transcetamol.doctorverificationservice.dto.request.ApproveVerificationApplicationRequest;
import com.transcetamol.doctorverificationservice.dto.request.ForceReleaseReviewRequest;
import com.transcetamol.doctorverificationservice.dto.request.ReinstateDoctorRequest;
import com.transcetamol.doctorverificationservice.dto.request.RejectVerificationApplicationRequest;
import com.transcetamol.doctorverificationservice.dto.request.RequestApplicationChangesRequest;
import com.transcetamol.doctorverificationservice.dto.request.ReviewVerificationDocumentRequest;
import com.transcetamol.doctorverificationservice.dto.request.RevokeDoctorRequest;
import com.transcetamol.doctorverificationservice.dto.request.SuspendDoctorRequest;
import com.transcetamol.doctorverificationservice.dto.response.DoctorVerificationResponse;
import com.transcetamol.doctorverificationservice.dto.response.VerificationApplicationSummaryResponse;
import com.transcetamol.doctorverificationservice.exception.VerificationConflictException;
import com.transcetamol.doctorverificationservice.exception.VerificationForbiddenException;
import com.transcetamol.doctorverificationservice.exception.VerificationNotFoundException;
import com.transcetamol.doctorverificationservice.exception.VerificationRuleException;
import com.transcetamol.doctorverificationservice.exception.VerificationValidationException;
import com.transcetamol.doctorverificationservice.models.DoctorVerification;
import com.transcetamol.doctorverificationservice.models.VerificationApplication;
import com.transcetamol.doctorverificationservice.models.VerificationCase;
import com.transcetamol.doctorverificationservice.models.VerificationDocument;
import com.transcetamol.doctorverificationservice.models.VerificationReview;
import com.transcetamol.doctorverificationservice.models.enums.ChangeActorType;
import com.transcetamol.doctorverificationservice.models.enums.DoctorAccessSyncStatus;
import com.transcetamol.doctorverificationservice.models.enums.DoctorVerificationStatus;
import com.transcetamol.doctorverificationservice.models.enums.DocumentReviewStatus;
import com.transcetamol.doctorverificationservice.models.enums.OutboxEventType;
import com.transcetamol.doctorverificationservice.models.enums.ProfessionalCategory;
import com.transcetamol.doctorverificationservice.models.enums.VerificationApplicationStatus;
import com.transcetamol.doctorverificationservice.models.enums.VerificationCaseStatus;
import com.transcetamol.doctorverificationservice.models.enums.VerificationDecision;
import com.transcetamol.doctorverificationservice.repository.DoctorVerificationRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationApplicationRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationCaseRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationDocumentRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationReviewRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AdminVerificationService {

    private static final int MAX_PAGE_SIZE = 100;

    private final VerificationCaseRepository caseRepository;
    private final VerificationApplicationRepository applicationRepository;
    private final VerificationDocumentRepository documentRepository;
    private final VerificationReviewRepository reviewRepository;
    private final DoctorVerificationRepository doctorVerificationRepository;
    private final VerificationDocumentPolicy documentPolicy;
    private final VerificationAuditService auditService;
    private final DoctorStatusService doctorStatusService;
    private final OutboxService outboxService;
    private final VerificationQueryService queryService;
    private final FileServiceClient files;

    public AdminVerificationService(VerificationCaseRepository caseRepository,
                                    VerificationApplicationRepository applicationRepository,
                                    VerificationDocumentRepository documentRepository,
                                    VerificationReviewRepository reviewRepository,
                                    DoctorVerificationRepository doctorVerificationRepository,
                                    VerificationDocumentPolicy documentPolicy,
                                    VerificationAuditService auditService,
                                    DoctorStatusService doctorStatusService,
                                    OutboxService outboxService,
                                    VerificationQueryService queryService, FileServiceClient files) {
        this.caseRepository = caseRepository;
        this.applicationRepository = applicationRepository;
        this.documentRepository = documentRepository;
        this.reviewRepository = reviewRepository;
        this.doctorVerificationRepository = doctorVerificationRepository;
        this.documentPolicy = documentPolicy;
        this.auditService = auditService;
        this.doctorStatusService = doctorStatusService;
        this.outboxService = outboxService;
        this.queryService = queryService;
        this.files = files;
    }

    @Transactional(readOnly = true)
    public Page<VerificationApplication> reviewQueuePage(VerificationApplicationStatus status,
                                                         ProfessionalCategory category,
                                                         int page, int size, String sort, String dir) {
        int safeSize = Math.min(size < 1 ? 20 : size, MAX_PAGE_SIZE);
        int safePage = Math.max(page, 0);
        Sort sortBy = buildSort(sort, dir);
        Pageable pageable = PageRequest.of(safePage, safeSize, sortBy);
        if (status != null && category != null) {
            return applicationRepository.findByStatusAndProfessionalCategory(status, category, pageable);
        }
        if (status != null) {
            return applicationRepository.findByStatus(status, pageable);
        }
        if (category != null) {
            return applicationRepository.findByProfessionalCategory(category, pageable);
        }
        return applicationRepository.findAll(pageable);
    }

    @Transactional
    public void startReview(UUID applicationId, UUID adminUserId) {
        VerificationApplication application = requireApplication(applicationId);
        requireNotSelfReview(application, adminUserId);
        if (application.getStatus() != VerificationApplicationStatus.SUBMITTED) {
            throw new VerificationConflictException(
                    "Only a SUBMITTED application can be claimed (current: " + application.getStatus() + ")");
        }
        application.setStatus(VerificationApplicationStatus.UNDER_REVIEW);
        application.setAssignedReviewerUserId(adminUserId);
        application.setReviewedAt(Instant.now());
        applicationRepository.save(application);
        audit(applicationId, adminUserId, "REVIEW_STARTED", null);
    }

    @Transactional
    public void releaseReview(UUID applicationId, UUID adminUserId) {
        VerificationApplication application = requireApplication(applicationId);
        requireUnderReview(application);
        requireClaimedBy(application, adminUserId);
        application.setStatus(VerificationApplicationStatus.SUBMITTED);
        application.setAssignedReviewerUserId(null);
        applicationRepository.save(application);
        audit(applicationId, adminUserId, "REVIEW_RELEASED", null);
    }

    @Transactional
    public void forceReleaseReview(UUID applicationId, UUID adminUserId, ForceReleaseReviewRequest request) {
        VerificationApplication application = requireApplication(applicationId);
        requireUnderReview(application);
        application.setStatus(VerificationApplicationStatus.SUBMITTED);
        application.setAssignedReviewerUserId(null);
        applicationRepository.save(application);
        audit(applicationId, adminUserId, "REVIEW_FORCE_RELEASED", request.getReason());
    }

    public void streamEvidence(UUID applicationId, UUID documentId, jakarta.servlet.http.HttpServletResponse response) {
        var application = requireApplication(applicationId);
        var document = documentRepository.findByIdAndApplicationId(documentId, applicationId)
                .orElseThrow(() -> new VerificationNotFoundException("Document not found in this application"));
        var owner = caseRepository.findById(application.getCaseId())
                .orElseThrow(() -> new VerificationNotFoundException("Verification case not found"));
        files.streamEvidence(document.getFileId(), owner.getDoctorUserId(), document.getChecksum(), response);
    }

    @Transactional
    public void reviewDocument(UUID applicationId, UUID documentId, UUID adminUserId,
                               ReviewVerificationDocumentRequest request) {
        VerificationApplication application = requireApplication(applicationId);
        requireNotSelfReview(application, adminUserId);
        requireUnderReview(application);
        requireClaimedBy(application, adminUserId);

        if (request.getStatus() == DocumentReviewStatus.PENDING) {
            throw new VerificationValidationException("Document review status must be ACCEPTED or REJECTED");
        }
        if (request.getStatus() == DocumentReviewStatus.REJECTED
                && (request.getComment() == null || request.getComment().isBlank())) {
            throw new VerificationRuleException("Rejecting a document requires a comment");
        }

        VerificationDocument document = documentRepository.findByIdAndApplicationId(documentId, applicationId)
                .orElseThrow(() -> new VerificationNotFoundException("Document not found in this application"));
        document.setReviewStatus(request.getStatus());
        document.setReviewComment(request.getComment());
        document.setReviewedByUserId(adminUserId);
        document.setReviewedAt(Instant.now());
        documentRepository.save(document);
        audit(applicationId, adminUserId, "DOCUMENT_REVIEWED", request.getComment(),
                Map.of("documentId", documentId.toString(), "verdict", request.getStatus().name()));
    }

    @Transactional
    public UUID requestChanges(UUID applicationId, UUID adminUserId, RequestApplicationChangesRequest request) {
        VerificationApplication application = requireApplication(applicationId);
        requireNotSelfReview(application, adminUserId);
        requireUnderReview(application);
        requireClaimedBy(application, adminUserId);

        VerificationCase verificationCase = caseRepository.findById(application.getCaseId())
                .orElseThrow(() -> new VerificationNotFoundException("Verification case not found"));

        saveReview(application, adminUserId, VerificationDecision.REQUEST_CHANGES, request.getReason());

        application.setStatus(VerificationApplicationStatus.CHANGES_REQUESTED);
        application.setReviewedAt(Instant.now());
        applicationRepository.save(application);

        int nextRevision = verificationCase.getCurrentRevisionNumber() + 1;
        verificationCase.setCurrentRevisionNumber(nextRevision);
        caseRepository.save(verificationCase);

        VerificationApplication newDraft = new VerificationApplication();
        newDraft.setCaseId(verificationCase.getId());
        newDraft.setRevisionNumber(nextRevision);
        newDraft.setStatus(VerificationApplicationStatus.DRAFT);
        newDraft.setDoctorProfileId(application.getDoctorProfileId());
        newDraft.setProfessionalCategory(application.getProfessionalCategory());
        newDraft.setSpecialtyId(application.getSpecialtyId());
        newDraft.setLicenceNumber(application.getLicenceNumber());
        newDraft.setLicenseIssuingAuthority(application.getLicenseIssuingAuthority());
        newDraft.setLicenseIssuingCountry(application.getLicenseIssuingCountry());
        newDraft.setLicenseIssuedOn(application.getLicenseIssuedOn());
        newDraft.setLicenseExpiresOn(application.getLicenseExpiresOn());
        newDraft.setApplicantNote(null);
        applicationRepository.save(newDraft);

        outboxService.enqueue(newDraft.getId(), "VERIFICATION_APPLICATION",
                OutboxEventType.VERIFICATION_CHANGES_REQUESTED,
                Map.of(
                        "applicationId", newDraft.getId().toString(),
                        "previousApplicationId", applicationId.toString(),
                        "caseId", verificationCase.getId().toString(),
                        "doctorUserId", verificationCase.getDoctorUserId().toString(),
                        "revision", nextRevision,
                        "reason", request.getReason()
                ));

        audit(applicationId, adminUserId, "CHANGES_REQUESTED", request.getReason());
        return newDraft.getId();
    }

    @Transactional
    public void approve(UUID applicationId, UUID adminUserId, ApproveVerificationApplicationRequest request) {
        VerificationApplication application = requireApplication(applicationId);
        requireNotSelfReview(application, adminUserId);
        requireUnderReview(application);
        requireClaimedBy(application, adminUserId);

        List<VerificationDocument> documents =
                documentRepository.findByApplicationIdOrderByCreatedAtAsc(applicationId);
        if (!documentPolicy.allMandatoryAccepted(documents, application.getProfessionalCategory())) {
            throw new VerificationRuleException(
                    "Every mandatory document must be ACCEPTED before approving (missing accepted: "
                            + documentPolicy.missingTypes(documents, application.getProfessionalCategory()) + ")");
        }

        VerificationCase verificationCase = caseRepository.findById(application.getCaseId())
                .orElseThrow(() -> new VerificationNotFoundException("Verification case not found"));

        saveReview(application, adminUserId, VerificationDecision.APPROVE, request.getComment());

        application.setStatus(VerificationApplicationStatus.APPROVED);
        application.setReviewedAt(Instant.now());
        application.setDecidedAt(Instant.now());
        applicationRepository.save(application);

        verificationCase.setStatus(VerificationCaseStatus.APPROVED);
        verificationCase.setClosedAt(Instant.now());
        caseRepository.save(verificationCase);

        DoctorVerification dv = doctorStatusService.getOrCreate(verificationCase.getDoctorUserId());
        dv.setApprovedApplicationId(applicationId);
        dv.setNormalizedLicenseNumber(LicenceNumberNormalizer.normalize(application.getLicenceNumber()));
        dv.setDoctorAccessDesired(true);
        dv.setAccessSyncStatus(DoctorAccessSyncStatus.PENDING);
        doctorStatusService.transitionTo(dv, DoctorVerificationStatus.VERIFIED,
                ChangeActorType.ADMIN, adminUserId, request.getComment(), applicationId);

        UUID doctorUserId = verificationCase.getDoctorUserId();
        outboxService.enqueue(doctorUserId, "DOCTOR_VERIFICATION",
                OutboxEventType.DOCTOR_VERIFICATION_APPROVED,
                Map.of(
                        "doctorUserId", doctorUserId.toString(),
                        "applicationId", applicationId.toString(),
                        "verificationStatus", DoctorVerificationStatus.VERIFIED.name()
                ));
        outboxService.enqueue(doctorUserId, "DOCTOR_VERIFICATION",
                OutboxEventType.DOCTOR_ACCESS_CHANGE_REQUESTED,
                Map.of(
                        "doctorUserId", doctorUserId.toString(),
                        "desiredAccess", true,
                        "verificationStatus", DoctorVerificationStatus.VERIFIED.name()
                ));

        audit(applicationId, adminUserId, "APPLICATION_APPROVED", request.getComment());
    }

    @Transactional
    public void reject(UUID applicationId, UUID adminUserId, RejectVerificationApplicationRequest request) {
        VerificationApplication application = requireApplication(applicationId);
        requireNotSelfReview(application, adminUserId);
        requireUnderReview(application);
        requireClaimedBy(application, adminUserId);

        VerificationCase verificationCase = caseRepository.findById(application.getCaseId())
                .orElseThrow(() -> new VerificationNotFoundException("Verification case not found"));

        saveReview(application, adminUserId, VerificationDecision.REJECT, request.getReason());

        application.setStatus(VerificationApplicationStatus.REJECTED);
        application.setReviewedAt(Instant.now());
        application.setDecidedAt(Instant.now());
        applicationRepository.save(application);

        verificationCase.setStatus(VerificationCaseStatus.REJECTED);
        verificationCase.setClosedAt(Instant.now());
        caseRepository.save(verificationCase);

        DoctorVerification dv = doctorStatusService.getOrCreate(verificationCase.getDoctorUserId());
        dv.setDoctorAccessDesired(false);
        dv.setAccessSyncStatus(DoctorAccessSyncStatus.NOT_REQUIRED);
        dv.setNormalizedLicenseNumber(LicenceNumberNormalizer.normalize(application.getLicenceNumber()));
        doctorStatusService.transitionTo(dv, DoctorVerificationStatus.REJECTED,
                ChangeActorType.ADMIN, adminUserId, request.getReason(), applicationId);

        UUID doctorUserId = verificationCase.getDoctorUserId();
        outboxService.enqueue(doctorUserId, "DOCTOR_VERIFICATION",
                OutboxEventType.DOCTOR_VERIFICATION_REJECTED,
                Map.of(
                        "doctorUserId", doctorUserId.toString(),
                        "applicationId", applicationId.toString(),
                        "verificationStatus", DoctorVerificationStatus.REJECTED.name(),
                        "reason", request.getReason()
                ));

        audit(applicationId, adminUserId, "APPLICATION_REJECTED", request.getReason());
    }

    @Transactional(readOnly = true)
    public DoctorVerificationResponse getDoctorStatus(UUID doctorUserId) {
        DoctorVerification dv = doctorVerificationRepository.findByDoctorUserId(doctorUserId)
                .orElseThrow(() -> new VerificationNotFoundException("Doctor verification not found"));
        return queryService.toDoctorVerificationResponse(dv);
    }

    @Transactional
    public void suspend(UUID doctorUserId, UUID adminUserId, SuspendDoctorRequest request) {
        DoctorVerification dv = requireDoctor(doctorUserId);
        if (dv.getStatus() != DoctorVerificationStatus.VERIFIED) {
            throw new VerificationConflictException(
                    "Only a VERIFIED doctor can be suspended (current: " + dv.getStatus() + ")");
        }
        dv.setAccessSyncStatus(DoctorAccessSyncStatus.PENDING);
        doctorStatusService.transitionTo(dv, DoctorVerificationStatus.SUSPENDED,
                ChangeActorType.ADMIN, adminUserId, request.getReason(), dv.getApprovedApplicationId());
        enqueueStatusEvents(doctorUserId, OutboxEventType.DOCTOR_VERIFICATION_SUSPENDED,
                DoctorVerificationStatus.SUSPENDED, false, request.getReason());
        auditDoctorEvent(doctorUserId, adminUserId, "DOCTOR_SUSPENDED", request.getReason());
    }

    @Transactional
    public void reinstate(UUID doctorUserId, UUID adminUserId, ReinstateDoctorRequest request) {
        DoctorVerification dv = requireDoctor(doctorUserId);
        if (dv.getStatus() != DoctorVerificationStatus.SUSPENDED) {
            throw new VerificationConflictException(
                    "Only a SUSPENDED doctor can be reinstated (current: " + dv.getStatus() + ")");
        }
        dv.setAccessSyncStatus(DoctorAccessSyncStatus.PENDING);
        doctorStatusService.transitionTo(dv, DoctorVerificationStatus.VERIFIED,
                ChangeActorType.ADMIN, adminUserId, request.getReason(), dv.getApprovedApplicationId());
        enqueueStatusEvents(doctorUserId, OutboxEventType.DOCTOR_VERIFICATION_REINSTATED,
                DoctorVerificationStatus.VERIFIED, true, request.getReason());
        auditDoctorEvent(doctorUserId, adminUserId, "DOCTOR_REINSTATED", request.getReason());
    }

    @Transactional
    public void revoke(UUID doctorUserId, UUID adminUserId, RevokeDoctorRequest request) {
        if (!"REVOKE".equalsIgnoreCase(request.getConfirmation())) {
            throw new VerificationValidationException("confirmPassword must equal REVOKE");
        }
        DoctorVerification dv = requireDoctor(doctorUserId);
        if (dv.getStatus() != DoctorVerificationStatus.VERIFIED
                && dv.getStatus() != DoctorVerificationStatus.SUSPENDED) {
            throw new VerificationConflictException(
                    "Only a VERIFIED or SUSPENDED doctor can be revoked (current: " + dv.getStatus() + ")");
        }
        dv.setDoctorAccessDesired(false);
        dv.setAccessSyncStatus(DoctorAccessSyncStatus.PENDING);
        doctorStatusService.transitionTo(dv, DoctorVerificationStatus.REVOKED,
                ChangeActorType.ADMIN, adminUserId, request.getReason(), dv.getApprovedApplicationId());
        enqueueStatusEvents(doctorUserId, OutboxEventType.DOCTOR_VERIFICATION_REVOKED,
                DoctorVerificationStatus.REVOKED, false, request.getReason());
        auditDoctorEvent(doctorUserId, adminUserId, "DOCTOR_REVOKED", request.getReason());
    }

    private void auditDoctorEvent(UUID doctorUserId, UUID adminUserId, String action, String reason) {
        auditService.record(null, null, action, ChangeActorType.ADMIN, adminUserId,
                reason, Map.of("doctorUserId", doctorUserId.toString()).toString(), null);
    }

    // ==================== helpers ====================

    private void enqueueStatusEvents(UUID doctorUserId, OutboxEventType statusEvent,
                                     DoctorVerificationStatus newStatus, boolean desiredAccess, String reason) {
        outboxService.enqueue(doctorUserId, "DOCTOR_VERIFICATION", statusEvent,
                Map.of(
                        "doctorUserId", doctorUserId.toString(),
                        "verificationStatus", newStatus.name(),
                        "reason", reason
                ));
        outboxService.enqueue(doctorUserId, "DOCTOR_VERIFICATION",
                OutboxEventType.DOCTOR_ACCESS_CHANGE_REQUESTED,
                Map.of(
                        "doctorUserId", doctorUserId.toString(),
                        "desiredAccess", desiredAccess,
                        "verificationStatus", newStatus.name()
                ));
    }

    private void saveReview(VerificationApplication application, UUID adminUserId,
                            VerificationDecision decision, String reason) {
        VerificationReview review = new VerificationReview();
        review.setApplicationId(application.getId());
        review.setDecision(decision);
        review.setReason(reason);
        review.setReviewedByUserId(adminUserId);
        reviewRepository.save(review);
    }

    private void requireUnderReview(VerificationApplication application) {
        if (application.getStatus() != VerificationApplicationStatus.UNDER_REVIEW) {
            throw new VerificationConflictException(
                    "Operation requires an UNDER_REVIEW application (current: " + application.getStatus() + ")");
        }
    }

    private void requireClaimedBy(VerificationApplication application, UUID adminUserId) {
        if (application.getAssignedReviewerUserId() == null
                || !application.getAssignedReviewerUserId().equals(adminUserId)) {
            throw new VerificationForbiddenException(
                    "This application is claimed by another reviewer or is unassigned");
        }
    }

    private VerificationApplication requireApplication(UUID applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new VerificationNotFoundException("Application not found"));
    }

    private void requireNotSelfReview(VerificationApplication application, UUID adminUserId) {
        VerificationCase verificationCase = caseRepository.findById(application.getCaseId())
                .orElseThrow(() -> new VerificationNotFoundException("Verification case not found"));
        if (verificationCase.getDoctorUserId().equals(adminUserId)) {
            throw new VerificationForbiddenException("Self-review is forbidden; you cannot review your own application");
        }
    }

    private DoctorVerification requireDoctor(UUID doctorUserId) {
        return doctorVerificationRepository.findByDoctorUserId(doctorUserId)
                .orElseThrow(() -> new VerificationNotFoundException("Doctor verification not found"));
    }

    private void audit(UUID applicationId, UUID adminUserId, String action, String reason) {
        auditService.record(null, applicationId, action, ChangeActorType.ADMIN,
                adminUserId, reason, null, null);
    }

    private void audit(UUID applicationId, UUID adminUserId, String action, String reason,
                       Map<String, Object> metadata) {
        auditService.record(null, applicationId, action, ChangeActorType.ADMIN,
                adminUserId, reason, metadata == null ? null : metadata.toString(), null);
    }

    private Sort buildSort(String sort, String dir) {
        String field = "submittedAt";
        if (sort != null && List.of("submittedAt", "revisionNumber").contains(sort)) {
            field = sort;
        }
        Sort.Direction direction = dir == null || "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, field).and(Sort.by("id"));
    }
}
