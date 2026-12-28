package com.transcetamol.doctorverificationservice.service;

import com.transcetamol.doctorverificationservice.client.UserServiceClient;
import com.transcetamol.doctorverificationservice.config.VerificationRulesProperties;
import com.transcetamol.doctorverificationservice.dto.external.DoctorProfileSnapshot;
import com.transcetamol.doctorverificationservice.dto.external.UserSummarySnapshot;
import com.transcetamol.doctorverificationservice.dto.response.DoctorAccessStatusResponse;
import com.transcetamol.doctorverificationservice.dto.response.DoctorVerificationResponse;
import com.transcetamol.doctorverificationservice.dto.response.MyDoctorVerificationResponse;
import com.transcetamol.doctorverificationservice.dto.response.ProfessionalProfileEditabilityResponse;
import com.transcetamol.doctorverificationservice.dto.response.PageResponse;
import com.transcetamol.doctorverificationservice.dto.response.VerificationDocumentResponse;
import com.transcetamol.doctorverificationservice.dto.response.VerificationApplicationDetailResponse;
import com.transcetamol.doctorverificationservice.dto.response.VerificationApplicationSummaryResponse;
import com.transcetamol.doctorverificationservice.exception.VerificationNotFoundException;
import com.transcetamol.doctorverificationservice.models.DoctorVerification;
import com.transcetamol.doctorverificationservice.models.VerificationApplication;
import com.transcetamol.doctorverificationservice.models.VerificationCase;
import com.transcetamol.doctorverificationservice.models.VerificationDocument;
import com.transcetamol.doctorverificationservice.models.VerificationReview;
import com.transcetamol.doctorverificationservice.models.VerificationStatusHistory;
import com.transcetamol.doctorverificationservice.models.enums.DoctorAccessSyncStatus;
import com.transcetamol.doctorverificationservice.models.enums.DoctorVerificationStatus;
import com.transcetamol.doctorverificationservice.models.enums.VerificationApplicationStatus;
import com.transcetamol.doctorverificationservice.models.enums.VerificationCaseStatus;
import com.transcetamol.doctorverificationservice.models.enums.VerificationDocumentType;
import com.transcetamol.doctorverificationservice.repository.DoctorVerificationRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationApplicationRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationCaseRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationDocumentRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationReviewRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationStatusHistoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import com.transcetamol.doctorverificationservice.dto.response.VerificationDashboard;
import java.util.EnumMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class VerificationQueryService {

    private final VerificationCaseRepository caseRepository;
    private final VerificationApplicationRepository applicationRepository;
    private final VerificationDocumentRepository documentRepository;
    private final VerificationReviewRepository reviewRepository;
    private final DoctorVerificationRepository doctorVerificationRepository;
    private final VerificationStatusHistoryRepository statusHistoryRepository;
    private final UserServiceClient userServiceClient;
    private final VerificationRulesProperties rules;
    private final VerificationDocumentPolicy documentPolicy;
    private final DoctorStatusService doctorStatusService;

    public VerificationQueryService(VerificationCaseRepository caseRepository,
                                    VerificationApplicationRepository applicationRepository,
                                    VerificationDocumentRepository documentRepository,
                                    VerificationReviewRepository reviewRepository,
                                    DoctorVerificationRepository doctorVerificationRepository,
                                    VerificationStatusHistoryRepository statusHistoryRepository,
                                    UserServiceClient userServiceClient,
                                    VerificationRulesProperties rules,
                                    VerificationDocumentPolicy documentPolicy,
                                    DoctorStatusService doctorStatusService) {
        this.caseRepository = caseRepository;
        this.applicationRepository = applicationRepository;
        this.documentRepository = documentRepository;
        this.reviewRepository = reviewRepository;
        this.doctorVerificationRepository = doctorVerificationRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.userServiceClient = userServiceClient;
        this.rules = rules;
        this.documentPolicy = documentPolicy;
        this.doctorStatusService = doctorStatusService;
    }

    @Transactional(readOnly = true)
    public VerificationDashboard dashboard() {
        var counts = new EnumMap<VerificationApplicationStatus, Long>(VerificationApplicationStatus.class);
        for (var row : applicationRepository.countByApplicationStatus()) {
            counts.put(row.getStatus(), row.getTotal());
        }
        var pendingRows = applicationRepository.findTop5ByStatusOrderBySubmittedAtAscIdAsc(VerificationApplicationStatus.SUBMITTED);
        var reviewRows = reviewRepository.findTop5ByOrderByReviewedAtDescIdAsc();
        var failed = DoctorAccessSyncStatus.FAILED;
        var failedRows = doctorVerificationRepository.findTop5ByAccessSyncStatusOrderByUpdatedAtDescIdAsc(failed);
        var owners = new LinkedHashMap<UUID, UUID>();
        pendingRows.forEach(a -> owners.put(a.getId(), requireCase(a.getCaseId()).getDoctorUserId()));
        applicationRepository.findAllById(reviewRows.stream().map(VerificationReview::getApplicationId).toList())
                .forEach(a -> owners.put(a.getId(), requireCase(a.getCaseId()).getDoctorUserId()));
        var ids = new LinkedHashSet<>(owners.values());
        failedRows.forEach(d -> ids.add(d.getDoctorUserId()));
        var names = userServiceClient.names(ids);
        var pending = pendingRows.stream().map(a -> new VerificationDashboard.PendingApplication(
                a.getId(), a.getProfessionalCategory(), a.getStatus(), a.getSubmittedAt(), names.get(owners.get(a.getId())), owners.get(a.getId()))).toList();
        var decisions = reviewRows.stream().map(r -> new VerificationDashboard.RecentDecision(
                r.getApplicationId(), r.getDecision(), r.getReviewedAt(), names.get(owners.get(r.getApplicationId())))).toList();
        var failures = failedRows.stream().map(d -> new VerificationDashboard.SyncFailure(
                d.getDoctorUserId(), d.getAccessSyncStatus(), d.getUpdatedAt(), names.get(d.getDoctorUserId()))).toList();
        return new VerificationDashboard(Instant.now(),
                counts.getOrDefault(VerificationApplicationStatus.SUBMITTED, 0L),
                counts.getOrDefault(VerificationApplicationStatus.UNDER_REVIEW, 0L),
                counts.getOrDefault(VerificationApplicationStatus.CHANGES_REQUESTED, 0L),
                counts.getOrDefault(VerificationApplicationStatus.APPROVED, 0L),
                counts.getOrDefault(VerificationApplicationStatus.REJECTED, 0L),
                doctorVerificationRepository.countByAccessSyncStatus(failed), pending, decisions, failures);
    }

    @Transactional(readOnly = true)
    public MyDoctorVerificationResponse myDoctorVerification(UUID doctorUserId) {
        DoctorVerification dv = doctorVerificationRepository.findByDoctorUserId(doctorUserId).orElse(null);
        DoctorVerificationStatus verificationStatus =
                dv == null ? DoctorVerificationStatus.NOT_SUBMITTED : dv.getStatus();
        DoctorAccessSyncStatus accessSyncStatus =
                dv == null ? DoctorAccessSyncStatus.NOT_REQUIRED : dv.getAccessSyncStatus();

        VerificationCase openCase =
                caseRepository.findByDoctorUserIdAndStatus(doctorUserId, VerificationCaseStatus.OPEN).orElse(null);

        UUID openCaseId = openCase == null ? null : openCase.getId();
        VerificationApplication current = null;
        VerificationApplicationStatus currentStatus = null;
        Set<VerificationDocumentType> missing = Collections.emptySet();

        if (openCase != null) {
            current = applicationRepository.findByCaseIdAndRevisionNumber(
                    openCase.getId(), openCase.getCurrentRevisionNumber()).orElse(null);
            if (current != null) {
                currentStatus = current.getStatus();
            }
        }

        List<VerificationDocument> docs = current == null
                ? List.of()
                : documentRepository.findByApplicationIdOrderByCreatedAtAsc(current.getId());
        if (current != null) {
            missing = documentPolicy.missingTypes(docs, current.getProfessionalCategory());
        }

        Set<String> allowedActions = allowedApplicantActions(verificationStatus, openCase, current);

        return MyDoctorVerificationResponse.builder()
                .doctorUserId(doctorUserId)
                .verificationStatus(verificationStatus)
                .accessSyncStatus(accessSyncStatus)
                .canUseDoctorFeatures(doctorStatusService.canUseDoctorFeatures(dv))
                .openCaseId(openCaseId)
                .currentApplicationId(current == null ? null : current.getId())
                .currentApplicationStatus(currentStatus)
                .missingDocumentTypes(missing)
                .allowedActions(allowedActions)
                .build();
    }

    @Transactional(readOnly = true)
    public Page<VerificationCase> myCasesPage(UUID doctorUserId, int page, int size) {
        return caseRepository.findByDoctorUserId(doctorUserId,
                PageRequest.of(Math.max(page, 0), Math.min(size, 100)));
    }

    @Transactional(readOnly = true)
    public PageResponse<VerificationApplicationSummaryResponse> myCases(UUID doctorUserId, int page, int size) {
        Page<VerificationCase> cases = caseRepository.findByDoctorUserId(doctorUserId,
                PageRequest.of(Math.max(page, 0), Math.min(size, 100)));
        List<VerificationApplication> applications = new ArrayList<>();
        for (VerificationCase verificationCase : cases.getContent()) {
            applicationRepository.findTopByCaseIdOrderByRevisionNumberDesc(verificationCase.getId())
                    .ifPresent(applications::add);
        }
        return PageResponse.of(cases, summarize(applications));
    }

    @Transactional(readOnly = true)
    public VerificationApplicationDetailResponse getApplicantDetail(UUID applicationId, UUID doctorUserId) {
        VerificationApplication application = requireOwnedApplication(applicationId, doctorUserId);
        VerificationCase verificationCase = requireCase(application.getCaseId());
        return buildDetail(application, verificationCase, false, doctorUserId);
    }

    @Transactional(readOnly = true)
    public VerificationApplicationDetailResponse getAdminDetail(UUID applicationId, UUID adminUserId) {
        VerificationApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new VerificationNotFoundException("Application not found"));
        VerificationCase verificationCase = requireCase(application.getCaseId());
        return buildDetail(application, verificationCase, true, adminUserId);
    }

    @Transactional(readOnly = true)
    public DoctorAccessStatusResponse accessStatus(UUID doctorUserId) {
        DoctorVerification dv = doctorVerificationRepository.findByDoctorUserId(doctorUserId).orElse(null);
        return DoctorAccessStatusResponse.builder()
                .doctorUserId(doctorUserId)
                .verificationStatus(dv == null ? DoctorVerificationStatus.NOT_SUBMITTED : dv.getStatus())
                .doctorAccessAllowed(doctorStatusService.canUseDoctorFeatures(dv))
                .checkedAt(Instant.now())
                .build();
    }

    @Transactional(readOnly = true)
    public List<DoctorAccessStatusResponse> batchAccessStatus(List<UUID> doctorUserIds) {
        Map<UUID, DoctorVerification> byDoctor = new LinkedHashMap<>();
        for (DoctorVerification dv : doctorVerificationRepository.findAllByDoctorUserIdIn(doctorUserIds)) {
            byDoctor.put(dv.getDoctorUserId(), dv);
        }
        List<DoctorAccessStatusResponse> result = new ArrayList<>(doctorUserIds.size());
        for (UUID id : doctorUserIds) {
            DoctorVerification dv = byDoctor.get(id);
            result.add(DoctorAccessStatusResponse.builder()
                    .doctorUserId(id)
                    .verificationStatus(dv == null ? DoctorVerificationStatus.NOT_SUBMITTED : dv.getStatus())
                    .doctorAccessAllowed(doctorStatusService.canUseDoctorFeatures(dv))
                    .checkedAt(Instant.now())
                    .build());
        }
        return result;
    }

    @Transactional(readOnly = true)
    public ProfessionalProfileEditabilityResponse professionalProfileEditability(UUID doctorUserId) {
        DoctorVerification dv = doctorVerificationRepository.findByDoctorUserId(doctorUserId).orElse(null);
        if (dv == null) {
            return ProfessionalProfileEditabilityResponse.builder()
                    .doctorUserId(doctorUserId).editable(true).reasonCode("NO_VERIFICATION_RECORD").build();
        }
        return switch (dv.getStatus()) {
            case NOT_SUBMITTED -> editable(doctorUserId, "NOT_SUBMITTED");
            case REJECTED -> editable(doctorUserId, "REJECTED_APPLICATION");
            case PENDING -> locked(doctorUserId, "VERIFICATION_IN_PROGRESS");
            case VERIFIED, SUSPENDED -> locked(doctorUserId, "PROTECTED_LICENCE");
            case REVOKED -> locked(doctorUserId, "REVOKED_LICENCE");
        };
    }

    @Transactional(readOnly = true)
    public DoctorVerificationResponse toDoctorVerificationResponse(DoctorVerification dv) {
        List<VerificationStatusHistory> history =
                statusHistoryRepository.findByDoctorVerificationIdOrderByCreatedAtDesc(dv.getId());
        var ids = new LinkedHashSet<UUID>();
        ids.add(dv.getDoctorUserId());
        history.forEach(h -> { if (h.getActorUserId() != null) ids.add(h.getActorUserId()); });
        var names = userServiceClient.names(ids);
        List<DoctorVerificationResponse.HistoryEntry> entries = history.stream()
                .map(h -> DoctorVerificationResponse.HistoryEntry.builder()
                        .previousStatus(h.getPreviousStatus())
                        .newStatus(h.getNewStatus())
                        .actorType(h.getActorType() == null ? null : h.getActorType().name())
                        .actorUserId(h.getActorUserId())
                        .reviewerName(names.get(h.getActorUserId()))
                        .reason(h.getReason())
                        .sourceApplicationId(h.getSourceApplicationId())
                        .createdAt(h.getCreatedAt())
                        .build())
                .toList();
        return DoctorVerificationResponse.builder()
                .doctorUserId(dv.getDoctorUserId())
                .doctorName(names.get(dv.getDoctorUserId()))
                .status(dv.getStatus())
                .approvedApplicationId(dv.getApprovedApplicationId())
                .doctorAccessDesired(Boolean.TRUE.equals(dv.getDoctorAccessDesired()))
                .accessSyncStatus(dv.getAccessSyncStatus())
                .canUseDoctorFeatures(doctorStatusService.canUseDoctorFeatures(dv))
                .reason(dv.getReason())
                .currentStatusSince(dv.getCurrentStatusSince())
                .createdAt(dv.getCreatedAt())
                .updatedAt(dv.getUpdatedAt())
                .history(entries)
                .build();
    }

    @Transactional(readOnly = true)
    public List<VerificationApplicationSummaryResponse> summarize(List<VerificationApplication> applications) {
        if (applications.isEmpty()) {
            return List.of();
        }
        List<UUID> doctorIds = applications.stream()
                .map(a -> requireCase(a.getCaseId()).getDoctorUserId())
                .distinct()
                .toList();
        Map<UUID, UserSummarySnapshot> users = new LinkedHashMap<>();
        for (UserSummarySnapshot u : userServiceClient.getUserSummaries(doctorIds)) {
            users.put(u.getId(), u);
        }
        Map<UUID, DoctorProfileSnapshot> profiles = new LinkedHashMap<>();
        for (UUID doctorId : doctorIds) {
            DoctorProfileSnapshot profile = safeProfile(doctorId);
            if (profile != null) {
                profiles.put(doctorId, profile);
            }
        }

        List<VerificationApplicationSummaryResponse> result = new ArrayList<>(applications.size());
        for (VerificationApplication application : applications) {
            VerificationCase verificationCase = requireCase(application.getCaseId());
            UUID doctorUserId = verificationCase.getDoctorUserId();
            UserSummarySnapshot user = users.get(doctorUserId);
            DoctorProfileSnapshot profile = profiles.get(doctorUserId);
            result.add(mapSummary(application, verificationCase, user, profile));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public VerificationApplicationSummaryResponse summarizeOne(VerificationApplication application,
                                                               VerificationCase verificationCase) {
        UUID doctorUserId = verificationCase.getDoctorUserId();
        return mapSummary(application, verificationCase,
                userServiceClient.getUserSummary(doctorUserId), safeProfile(doctorUserId));
    }

    // ==================== helpers ====================

    private VerificationApplicationDetailResponse buildDetail(VerificationApplication application,
                                                              VerificationCase verificationCase,
                                                              boolean adminView,
                                                              UUID viewerUserId) {
        UUID doctorUserId = verificationCase.getDoctorUserId();
        UserSummarySnapshot user = userServiceClient.getUserSummary(doctorUserId);
        DoctorProfileSnapshot profile = safeProfile(doctorUserId);
        VerificationApplicationSummaryResponse summary =
                mapSummary(application, verificationCase, user, profile);

        List<VerificationDocumentResponse> documents =
                documentRepository.findByApplicationIdOrderByCreatedAtAsc(application.getId()).stream()
                        .map(VerificationDocumentMapper::toResponse)
                        .toList();

        VerificationApplicationDetailResponse.ReviewSnapshot review = null;
        VerificationReview finalReview = reviewRepository.findByApplicationId(application.getId()).orElse(null);
        var reviewerIds = new LinkedHashSet<UUID>();
        if (adminView) {
            if (application.getAssignedReviewerUserId() != null) reviewerIds.add(application.getAssignedReviewerUserId());
            if (finalReview != null) reviewerIds.add(finalReview.getReviewedByUserId());
            documents.forEach(doc -> { if (doc.getReviewedByUserId() != null) reviewerIds.add(doc.getReviewedByUserId()); });
        }
        var reviewerNames = userServiceClient.names(reviewerIds);
        documents.forEach(doc -> doc.setReviewerName(reviewerNames.get(doc.getReviewedByUserId())));
        if (finalReview != null) {
            review = VerificationApplicationDetailResponse.ReviewSnapshot.builder()
                    .decision(finalReview.getDecision().name())
                    .reason(finalReview.getReason())
                    .reviewedByUserId(finalReview.getReviewedByUserId())
                    .reviewerName(reviewerNames.get(finalReview.getReviewedByUserId()))
                    .reviewedAt(finalReview.getReviewedAt())
                    .build();
        }

        List<String> allowedActions;
        if (adminView) {
            allowedActions = adminAllowedActions(application, viewerUserId);
        } else {
            allowedActions = new ArrayList<>(applicantAllowedActions(application, verificationCase));
        }

        VerificationApplicationDetailResponse.ProfessionalSnapshot professional =
                VerificationApplicationDetailResponse.ProfessionalSnapshot.builder()
                        .licenceNumber(application.getLicenceNumber())
                        .licenseIssuingAuthority(application.getLicenseIssuingAuthority())
                        .licenseIssuingCountry(application.getLicenseIssuingCountry())
                        .licenseIssuedOn(application.getLicenseIssuedOn())
                        .licenseExpiresOn(application.getLicenseExpiresOn())
                        .build();

        return VerificationApplicationDetailResponse.builder()
                .summary(summary)
                .professionalSnapshot(professional)
                .applicantNote(application.getApplicantNote())
                .reviewerName(reviewerNames.get(application.getAssignedReviewerUserId()))
                .documents(documents)
                .finalReview(review)
                .allowedActions(allowedActions)
                .declarationVersion(rules.getDeclarationVersion())
                .build();
    }

    private VerificationApplicationSummaryResponse mapSummary(VerificationApplication application,
                                                              VerificationCase verificationCase,
                                                              UserSummarySnapshot user,
                                                              DoctorProfileSnapshot profile) {
        return VerificationApplicationSummaryResponse.builder()
                .applicationId(application.getId())
                .caseId(verificationCase.getId())
                .revision(application.getRevisionNumber())
                .status(application.getStatus())
                .doctorUserId(verificationCase.getDoctorUserId())
                .doctorFirstName(user == null ? null : user.getFirstname())
                .doctorLastName(user == null ? null : user.getLastname())
                .professionalCategory(application.getProfessionalCategory())
                .specialtyName(profile == null ? null : profile.getSpecialtyName())
                .assignedReviewerUserId(application.getAssignedReviewerUserId())
                .submittedAt(application.getSubmittedAt())
                .decidedAt(application.getDecidedAt())
                .build();
    }

    private Set<String> allowedApplicantActions(DoctorVerificationStatus verificationStatus,
                                                VerificationCase openCase,
                                                VerificationApplication current) {
        if (verificationStatus == DoctorVerificationStatus.REVOKED) {
            return new LinkedHashSet<>();
        }
        if (openCase == null || current == null) {
            Set<String> actions = new LinkedHashSet<>();
            actions.add("CREATE_APPLICATION");
            return actions;
        }
        return new LinkedHashSet<>(applicantAllowedActions(current, openCase));
    }

    private List<String> applicantAllowedActions(VerificationApplication application,
                                                 VerificationCase verificationCase) {
        if (!application.getRevisionNumber().equals(verificationCase.getCurrentRevisionNumber())) {
            return List.of();
        }
        return switch (application.getStatus()) {
            case DRAFT -> List.of("EDIT_DRAFT", "ADD_DOCUMENT", "REMOVE_DOCUMENT", "SUBMIT", "WITHDRAW");
            case SUBMITTED, UNDER_REVIEW -> List.of("WITHDRAW");
            default -> List.of();
        };
    }

    private List<String> adminAllowedActions(VerificationApplication application, UUID adminUserId) {
        return switch (application.getStatus()) {
            case SUBMITTED -> List.of("START_REVIEW");
            case UNDER_REVIEW -> {
                if (application.getAssignedReviewerUserId() != null
                        && application.getAssignedReviewerUserId().equals(adminUserId)) {
                    yield List.of("REVIEW_DOCUMENTS", "RELEASE_REVIEW", "REQUEST_CHANGES", "APPROVE", "REJECT");
                }
                yield List.of("FORCE_RELEASE_REVIEW");
            }
            default -> List.of();
        };
    }

    private VerificationApplication requireOwnedApplication(UUID applicationId, UUID doctorUserId) {
        VerificationApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new VerificationNotFoundException("Application not found"));
        VerificationCase verificationCase = requireCase(application.getCaseId());
        if (!verificationCase.getDoctorUserId().equals(doctorUserId)) {
            throw new VerificationNotFoundException("Application not found");
        }
        return application;
    }

    private VerificationCase requireCase(UUID caseId) {
        return caseRepository.findById(caseId)
                .orElseThrow(() -> new VerificationNotFoundException("Verification case not found"));
    }

    private DoctorProfileSnapshot safeProfile(UUID doctorUserId) {
        try {
            return userServiceClient.getDoctorProfile(doctorUserId);
        } catch (Exception e) {
            return null;
        }
    }

    private ProfessionalProfileEditabilityResponse editable(UUID doctorUserId, String reasonCode) {
        return ProfessionalProfileEditabilityResponse.builder()
                .doctorUserId(doctorUserId).editable(true).reasonCode(reasonCode).build();
    }

    private ProfessionalProfileEditabilityResponse locked(UUID doctorUserId, String reasonCode) {
        return ProfessionalProfileEditabilityResponse.builder()
                .doctorUserId(doctorUserId).editable(false).reasonCode(reasonCode).build();
    }

}
