package com.transcetamol.doctorverificationservice.models;

import com.transcetamol.doctorverificationservice.models.enums.ProfessionalCategory;
import com.transcetamol.doctorverificationservice.models.enums.VerificationApplicationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "verification_applications",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_verification_applications_case_revision",
        columnNames = {"case_id", "revision_number"}),
    indexes = {
        @Index(name = "idx_verification_applications_case", columnList = "case_id"),
        @Index(name = "idx_verification_applications_status", columnList = "status")
    })
public class VerificationApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "case_id", nullable = false)
    private UUID caseId;

    @Column(name = "revision_number", nullable = false)
    private Integer revisionNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private VerificationApplicationStatus status = VerificationApplicationStatus.DRAFT;

    @Column(name = "doctor_profile_id", nullable = false)
    private UUID doctorProfileId;

    @Enumerated(EnumType.STRING)
    @Column(name = "professional_category", nullable = false, length = 32)
    private ProfessionalCategory professionalCategory;

    @Column(name = "specialty_id")
    private UUID specialtyId;

    @Column(name = "licence_number", nullable = false, length = 100)
    private String licenceNumber;

    @Column(name = "license_issuing_authority", nullable = false, length = 255)
    private String licenseIssuingAuthority;

    @Column(name = "license_issuing_country", nullable = false, length = 2)
    private String licenseIssuingCountry;

    @Column(name = "license_issued_on", nullable = false)
    private LocalDate licenseIssuedOn;

    @Column(name = "license_expires_on")
    private LocalDate licenseExpiresOn;

    @Column(name = "applicant_note", length = 2000)
    private String applicantNote;

    @Column(name = "assigned_reviewer_user_id")
    private UUID assignedReviewerUserId;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Version
    @Column(name = "version")
    private Long version;
}