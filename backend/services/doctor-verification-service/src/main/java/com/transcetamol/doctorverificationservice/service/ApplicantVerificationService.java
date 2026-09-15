package com.transcetamol.doctorverificationservice.service;

import com.transcetamol.doctorverificationservice.client.FileServiceClient;
import com.transcetamol.doctorverificationservice.client.UserServiceClient;
import com.transcetamol.doctorverificationservice.config.VerificationRulesProperties;
import com.transcetamol.doctorverificationservice.dto.external.DoctorProfileSnapshot;
import com.transcetamol.doctorverificationservice.dto.external.FileMetadataSnapshot;
import com.transcetamol.doctorverificationservice.dto.request.AddVerificationDocumentRequest;
import com.transcetamol.doctorverificationservice.dto.request.CreateVerificationApplicationRequest;
import com.transcetamol.doctorverificationservice.dto.request.SubmitVerificationApplicationRequest;
import com.transcetamol.doctorverificationservice.dto.request.UpdateVerificationApplicationRequest;
import com.transcetamol.doctorverificationservice.dto.request.WithdrawApplicationRequest;
import com.transcetamol.doctorverificationservice.dto.response.VerificationDocumentResponse;
import com.transcetamol.doctorverificationservice.exception.VerificationConflictException;
import com.transcetamol.doctorverificationservice.exception.VerificationNotFoundException;
import com.transcetamol.doctorverificationservice.exception.VerificationRuleException;
import com.transcetamol.doctorverificationservice.exception.VerificationValidationException;
import com.transcetamol.doctorverificationservice.models.DoctorVerification;
import com.transcetamol.doctorverificationservice.models.VerificationApplication;
import com.transcetamol.doctorverificationservice.models.VerificationCase;
import com.transcetamol.doctorverificationservice.models.VerificationDocument;
import com.transcetamol.doctorverificationservice.models.enums.ChangeActorType;
import com.transcetamol.doctorverificationservice.models.enums.DoctorAccessSyncStatus;
import com.transcetamol.doctorverificationservice.models.enums.DoctorVerificationStatus;
import com.transcetamol.doctorverificationservice.models.enums.OutboxEventType;
import com.transcetamol.doctorverificationservice.models.enums.VerificationApplicationStatus;
import com.transcetamol.doctorverificationservice.models.enums.VerificationCaseStatus;
import com.transcetamol.doctorverificationservice.repository.DoctorVerificationRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationApplicationRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationCaseRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationDocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ApplicantVerificationService {

    private static final EnumSet<DoctorVerificationStatus> TERMINAL_BLOCKING_SUBMISSION =
            EnumSet.of(DoctorVerificationStatus.REVOKED);
    private static final EnumSet<DoctorVerificationStatus> VERIFIED_BLOCKING_NEW_CASE =
            EnumSet.of(DoctorVerificationStatus.VERIFIED, DoctorVerificationStatus.SUSPENDED);

    private final VerificationCaseRepository caseRepository;
    private final VerificationApplicationRepository applicationRepository;
    private final VerificationDocumentRepository documentRepository;
    private final DoctorVerificationRepository doctorVerificationRepository;
    private final UserServiceClient userServiceClient;
    private final FileServiceClient fileServiceClient;
    private final VerificationRulesProperties rules;
    private final VerificationDocumentPolicy documentPolicy;
    private final VerificationAuditService auditService;
    private final DoctorStatusService doctorStatusService;
    private final OutboxService outboxService;

    public ApplicantVerificationService(VerificationCaseRepository caseRepository,
                                        VerificationApplicationRepository applicationRepository,
                                        VerificationDocumentRepository documentRepository,
                                        DoctorVerificationRepository doctorVerificationRepository,
                                        UserServiceClient userServiceClient,
                                        FileServiceClient fileServiceClient,
                                        VerificationRulesProperties rules,
                                        VerificationDocumentPolicy documentPolicy,
                                        VerificationAuditService auditService,
                                        DoctorStatusService doctorStatusService,
                                        OutboxService outboxService) {
        this.caseRepository = caseRepository;
        this.applicationRepository = applicationRepository;
        this.documentRepository = documentRepository;
        this.doctorVerificationRepository = doctorVerificationRepository;
        this.userServiceClient = userServiceClient;
        this.fileServiceClient = fileServiceClient;
        this.rules = rules;
        this.documentPolicy = documentPolicy;
        this.auditService = auditService;
        this.doctorStatusService = doctorStatusService;
        this.outboxService = outboxService;
    }

    @Transactional
    public UUID createApplication(UUID doctorUserId, CreateVerificationApplicationRequest request) {
        DoctorVerification dv = doctorVerificationRepository.findByDoctorUserId(doctorUserId).orElse(null);
        if (dv != null && VERIFIED_BLOCKING_NEW_CASE.contains(dv.getStatus())) {
            throw new VerificationConflictException(
                    "Doctor is already " + dv.getStatus().name().toLowerCase() + "; no new case can be opened");
        }
        if (dv != null && TERMINAL_BLOCKING_SUBMISSION.contains(dv.getStatus())) {
            throw new VerificationRuleException("Revoked doctors cannot create a new verification case");
        }
        if (caseRepository.existsByDoctorUserIdAndStatus(doctorUserId, VerificationCaseStatus.OPEN)) {
            throw new VerificationConflictException("An open verification case already exists for this doctor");
        }

        DoctorProfileSnapshot profile = userServiceClient.getDoctorProfile(doctorUserId);
        requireLicencePresent(profile);

        validateLicenceDates(request.getLicenseIssuedOn(), request.getLicenseExpiresOn());

        VerificationCase verificationCase = new VerificationCase();
        verificationCase.setDoctorUserId(doctorUserId);
        verificationCase.setCurrentRevisionNumber(1);
        caseRepository.save(verificationCase);

        VerificationApplication application = new VerificationApplication();
        application.setCaseId(verificationCase.getId());
        application.setRevisionNumber(1);
        application.setStatus(VerificationApplicationStatus.DRAFT);
        application.setDoctorProfileId(profile.getId());
        application.setProfessionalCategory(request.getProfessionalCategory());
        application.setSpecialtyId(profile.getSpecialtyId());
        application.setLicenceNumber(profile.getLicenseNumber());
        application.setLicenseIssuingAuthority(request.getLicenseIssuingAuthority());
        application.setLicenseIssuingCountry(request.getLicenseIssuingCountry().toUpperCase());
        application.setLicenseIssuedOn(request.getLicenseIssuedOn());
        application.setLicenseExpiresOn(request.getLicenseExpiresOn());
        application.setApplicantNote(request.getApplicantNote());
        applicationRepository.save(application);

        audit(verificationCase.getId(), application.getId(), doctorUserId,
                "APPLICATION_CREATED", null, createAuditMetadata(application));
        return application.getId();
    }

    @Transactional
    public void updateDraft(UUID applicationId, UUID doctorUserId, UpdateVerificationApplicationRequest request) {
        if (allFieldsNull(request)) {
            throw new VerificationValidationException("At least one editable field must be provided");
        }
        Owned<VerificationApplication> owned = requireOwnedCurrentDraft(applicationId, doctorUserId);
        VerificationApplication application = owned.application();

        if (request.getProfessionalCategory() != null) {
            application.setProfessionalCategory(request.getProfessionalCategory());
        }
        if (request.getLicenseIssuingAuthority() != null) {
            application.setLicenseIssuingAuthority(request.getLicenseIssuingAuthority());
        }
        if (request.getLicenseIssuingCountry() != null) {
            application.setLicenseIssuingCountry(request.getLicenseIssuingCountry().toUpperCase());
        }
        if (request.getLicenseIssuedOn() != null) {
            application.setLicenseIssuedOn(request.getLicenseIssuedOn());
        }
        if (request.getLicenseExpiresOn() != null) {
            application.setLicenseExpiresOn(request.getLicenseExpiresOn());
        }
        if (request.getApplicantNote() != null) {
            application.setApplicantNote(request.getApplicantNote());
        }
        validateLicenceDates(application.getLicenseIssuedOn(), application.getLicenseExpiresOn());
        applicationRepository.save(application);

        audit(owned.caseId(), applicationId, doctorUserId, "APPLICATION_UPDATED", null, null);
    }

    @Transactional
    public VerificationDocumentResponse addDocument(UUID applicationId, UUID doctorUserId,
                                                    AddVerificationDocumentRequest request) {
        Owned<VerificationApplication> owned = requireOwnedCurrentDraft(applicationId, doctorUserId);

        long count = documentRepository.countByApplicationId(applicationId);
        if (count >= rules.getMaxDocumentsPerApplication()) {
            throw new VerificationRuleException(
                    "A maximum of " + rules.getMaxDocumentsPerApplication() + " documents is allowed per application");
        }
        if (documentRepository.existsByApplicationIdAndFileId(applicationId, request.getFileId())) {
            throw new VerificationConflictException("This file is already attached to the application");
        }

        FileMetadataSnapshot file = fileServiceClient.getFileMetadata(request.getFileId(), doctorUserId);
        if (file == null) {
            throw new VerificationNotFoundException("File not found or not owned by you");
        }
        if (!"ACTIVE".equals(file.getStatus())) {
            throw new VerificationRuleException("File is not active (status: " + file.getStatus() + ")");
        }
        if (file.getSize() == null || file.getSize() <= 0) {
            throw new VerificationRuleException("File is empty");
        }
        if (!rules.getAllowedEvidenceMimeTypes().contains(file.getMimeType())) {
            throw new VerificationRuleException("File type not allowed for verification evidence: " + file.getMimeType());
        }
        if (!rules.getAllowedEvidenceFileCategories().contains(file.getCategory())) {
            throw new VerificationRuleException("File category not allowed for verification evidence: " + file.getCategory());
        }
        validateDocumentDates(request.getIssuedOn(), request.getExpiresOn());

        VerificationDocument document = new VerificationDocument();
        document.setApplicationId(applicationId);
        document.setFileId(request.getFileId());
        document.setDocumentType(request.getDocumentType());
        document.setDocumentNumber(request.getDocumentNumber());
        document.setIssuingAuthority(request.getIssuingAuthority());
        document.setIssuingCountry(request.getIssuingCountry() == null ? null : request.getIssuingCountry().toUpperCase());
        document.setIssuedOn(request.getIssuedOn());
        document.setExpiresOn(request.getExpiresOn());
        document.setFileName(file.getOriginalFilename());
        document.setMimeType(file.getMimeType());
        document.setFileSize(file.getSize());
        document.setChecksum(file.getChecksum());
        documentRepository.save(document);

        audit(owned.caseId(), applicationId, doctorUserId, "DOCUMENT_ADDED",
                null, Map.of("fileId", document.getFileId().toString(), "documentType", document.getDocumentType().name()));
        return toDocumentResponse(document);
    }

    @Transactional
    public void removeDocument(UUID applicationId, UUID documentId, UUID doctorUserId) {
        Owned<VerificationApplication> owned = requireOwnedCurrentDraft(applicationId, doctorUserId);
        VerificationDocument document = documentRepository.findByIdAndApplicationId(documentId, applicationId)
                .orElseThrow(() -> new VerificationNotFoundException("Document not found in this application"));
        documentRepository.deleteByIdAndApplicationId(documentId, applicationId);
        audit(owned.caseId(), applicationId, doctorUserId, "DOCUMENT_REMOVED",
                null, Map.of("fileId", document.getFileId().toString()));
    }

    @Transactional
    public void submit(UUID applicationId, UUID doctorUserId, SubmitVerificationApplicationRequest ignored) {
        Owned<VerificationApplication> owned = requireOwnedCurrentDraft(applicationId, doctorUserId);
        VerificationApplication application = owned.application();
        VerificationCase verificationCase = caseRepository.findById(application.getCaseId())
                .orElseThrow(() -> new VerificationNotFoundException("Verification case not found"));

        DoctorProfileSnapshot profile = userServiceClient.getDoctorProfile(doctorUserId);
        requireLicencePresent(profile);
        if (application.getProfessionalCategory() == com.transcetamol.doctorverificationservice.models.enums.ProfessionalCategory.SPECIALIST
                && application.getSpecialtyId() == null) {
            throw new VerificationRuleException("A specialist application requires a declared specialty");
        }

        List<VerificationDocument> documents = documentRepository.findByApplicationIdOrderByCreatedAtAsc(applicationId);
        var missing = documentPolicy.missingTypes(documents, application.getProfessionalCategory());
        if (!missing.isEmpty()) {
            throw new VerificationRuleException("Missing mandatory documents: " + missing);
        }
        validateFileIntegrity(documents, application.getCaseId(), doctorUserId);

        String normalized = LicenceNumberNormalizer.normalize(application.getLicenceNumber());
        assertLicenceUnique(doctorUserId, normalized, application);

        application.setStatus(VerificationApplicationStatus.SUBMITTED);
        application.setSubmittedAt(Instant.now());
        applicationRepository.save(application);

        DoctorVerification dv = doctorStatusService.getOrCreate(doctorUserId);
        doctorStatusService.transitionTo(dv, DoctorVerificationStatus.PENDING,
                ChangeActorType.APPLICANT, doctorUserId, null, applicationId);

        outboxService.enqueue(applicationId, "VERIFICATION_APPLICATION",
                OutboxEventType.VERIFICATION_APPLICATION_SUBMITTED,
                Map.of(
                        "applicationId", applicationId.toString(),
                        "caseId", verificationCase.getId().toString(),
                        "doctorUserId", doctorUserId.toString(),
                        "revision", application.getRevisionNumber(),
                        "submittedAt", application.getSubmittedAt().toString()
                ));

        audit(owned.caseId(), applicationId, doctorUserId, "APPLICATION_SUBMITTED",
                null, Map.of("licenceNumberNormalized", normalized));
    }

    @Transactional
    public void withdraw(UUID applicationId, UUID doctorUserId, WithdrawApplicationRequest request) {
        VerificationApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new VerificationNotFoundException("Application not found"));
        VerificationCase verificationCase = caseRepository.findById(application.getCaseId())
                .orElseThrow(() -> new VerificationNotFoundException("Verification case not found"));
        requireOwnership(verificationCase, doctorUserId);
        requireCurrentRevision(application, verificationCase);

        if (application.getStatus() != VerificationApplicationStatus.DRAFT
                && application.getStatus() != VerificationApplicationStatus.SUBMITTED
                && application.getStatus() != VerificationApplicationStatus.UNDER_REVIEW) {
            throw new VerificationConflictException(
                    "Only a DRAFT, SUBMITTED or UNDER_REVIEW application can be withdrawn (current: "
                            + application.getStatus() + ")");
        }

        String reason = request.getReason();
        application.setStatus(VerificationApplicationStatus.WITHDRAWN);
        applicationRepository.save(application);

        verificationCase.setStatus(VerificationCaseStatus.WITHDRAWN);
        verificationCase.setClosedAt(Instant.now());
        caseRepository.save(verificationCase);

        DoctorVerification dv = doctorVerificationRepository.findByDoctorUserId(doctorUserId).orElse(null);
        if (dv != null && dv.getStatus() == DoctorVerificationStatus.PENDING) {
            doctorStatusService.transitionTo(dv, DoctorVerificationStatus.NOT_SUBMITTED,
                    ChangeActorType.APPLICANT, doctorUserId, reason, applicationId);
        }

        audit(verificationCase.getId(), applicationId, doctorUserId, "APPLICATION_WITHDRAWN", reason, null);
    }

    // ==================== helpers ====================

    private Owned<VerificationApplication> requireOwnedCurrentDraft(UUID applicationId, UUID doctorUserId) {
        VerificationApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new VerificationNotFoundException("Application not found"));
        VerificationCase verificationCase = caseRepository.findById(application.getCaseId())
                .orElseThrow(() -> new VerificationNotFoundException("Verification case not found"));
        requireOwnership(verificationCase, doctorUserId);
        requireCurrentRevision(application, verificationCase);
        if (application.getStatus() != VerificationApplicationStatus.DRAFT) {
            throw new VerificationConflictException("Only the current DRAFT can be edited (current: "
                    + application.getStatus() + ")");
        }
        return new Owned<>(application, verificationCase.getId());
    }

    private void requireOwnership(VerificationCase verificationCase, UUID doctorUserId) {
        if (verificationCase.getDoctorUserId() == null || !verificationCase.getDoctorUserId().equals(doctorUserId)) {
            throw new VerificationNotFoundException("Application not found");
        }
    }

    private void requireCurrentRevision(VerificationApplication application, VerificationCase verificationCase) {
        if (!application.getRevisionNumber().equals(verificationCase.getCurrentRevisionNumber())) {
            throw new VerificationConflictException("Only the current revision of the case can be acted upon");
        }
    }

    private void requireLicencePresent(DoctorProfileSnapshot profile) {
        if (profile.getLicenseNumber() == null || profile.getLicenseNumber().isBlank()) {
            throw new VerificationRuleException(
                    "The doctor profile must contain a medical licence number before verification can start");
        }
    }

    private void validateLicenceDates(LocalDate issuedOn, LocalDate expiresOn) {
        if (issuedOn == null) {
            throw new VerificationValidationException("licenseIssuedOn is required");
        }
        if (expiresOn != null && expiresOn.isBefore(issuedOn)) {
            throw new VerificationValidationException("licenseExpiresOn must not be before licenseIssuedOn");
        }
    }

    private void validateDocumentDates(LocalDate issuedOn, LocalDate expiresOn) {
        if (issuedOn != null && expiresOn != null && expiresOn.isBefore(issuedOn)) {
            throw new VerificationValidationException("Document expiresOn must not be before issuedOn");
        }
    }

    private void validateFileIntegrity(List<VerificationDocument> documents, UUID caseId, UUID doctorUserId) {
        for (VerificationDocument document : documents) {
            FileMetadataSnapshot file = fileServiceClient.getFileMetadata(document.getFileId(), doctorUserId);
            if (file == null || !"ACTIVE".equals(file.getStatus())) {
                throw new VerificationRuleException(
                        "Evidence file is no longer valid: " + document.getFileId());
            }
            validateDocumentDates(document.getIssuedOn(), document.getExpiresOn());
        }
        if (documents.size() > rules.getMaxSubmittedDocuments()) {
            throw new VerificationRuleException("Too many documents attached to the application");
        }
    }

    private void assertLicenceUnique(UUID doctorUserId, String normalized, VerificationApplication application) {
        if (normalized == null) {
            throw new VerificationRuleException("A valid licence number is required");
        }
        doctorVerificationRepository.findByNormalizedLicenseNumber(normalized).ifPresent(existing -> {
            if (!existing.getDoctorUserId().equals(doctorUserId)
                    && isActiveLicenceStatus(existing.getStatus())) {
                throw new VerificationConflictException(
                        "This medical licence is already registered to another doctor");
            }
        });
    }

    private boolean isActiveLicenceStatus(DoctorVerificationStatus status) {
        return status == DoctorVerificationStatus.PENDING
                || status == DoctorVerificationStatus.VERIFIED
                || status == DoctorVerificationStatus.SUSPENDED
                || status == DoctorVerificationStatus.REVOKED;
    }

    private boolean allFieldsNull(UpdateVerificationApplicationRequest request) {
        return request.getProfessionalCategory() == null
                && request.getLicenseIssuingAuthority() == null
                && request.getLicenseIssuingCountry() == null
                && request.getLicenseIssuedOn() == null
                && request.getLicenseExpiresOn() == null
                && request.getApplicantNote() == null;
    }

    private void audit(UUID caseId, UUID applicationId, UUID actorUserId, String action,
                       String reason, Map<String, Object> metadata) {
        auditService.record(caseId, applicationId, action, ChangeActorType.APPLICANT,
                actorUserId, reason, metadata == null ? null : metadata.toString(), null);
    }

    private Map<String, Object> createAuditMetadata(VerificationApplication application) {
        return Map.of(
                "status", application.getStatus().name(),
                "revision", application.getRevisionNumber()
        );
    }

    private VerificationDocumentResponse toDocumentResponse(VerificationDocument document) {
        return VerificationDocumentResponse.builder()
                .documentId(document.getId())
                .fileId(document.getFileId())
                .documentType(document.getDocumentType())
                .documentNumber(document.getDocumentNumber())
                .issuingAuthority(document.getIssuingAuthority())
                .issuingCountry(document.getIssuingCountry())
                .issuedOn(document.getIssuedOn())
                .expiresOn(document.getExpiresOn())
                .fileName(document.getFileName())
                .mimeType(document.getMimeType())
                .size(document.getFileSize())
                .checksum(document.getChecksum())
                .reviewStatus(document.getReviewStatus())
                .reviewComment(document.getReviewComment())
                .reviewedByUserId(document.getReviewedByUserId())
                .reviewedAt(document.getReviewedAt())
                .build();
    }

    private record Owned<T>(T application, UUID caseId) {}
}