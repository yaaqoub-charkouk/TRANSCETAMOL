package com.transcetamol.doctorverificationservice.models;

import com.transcetamol.doctorverificationservice.models.enums.DoctorAccessSyncStatus;
import com.transcetamol.doctorverificationservice.models.enums.DoctorVerificationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "doctor_verifications", indexes = {
    @Index(name = "uq_doctor_verifications_doctor", columnList = "doctor_user_id", unique = true),
    @Index(name = "idx_doctor_verifications_status", columnList = "status")
})
public class DoctorVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "doctor_user_id", nullable = false)
    private UUID doctorUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private DoctorVerificationStatus status = DoctorVerificationStatus.NOT_SUBMITTED;

    @Column(name = "approved_application_id")
    private UUID approvedApplicationId;

    @Column(name = "normalized_license_number", length = 255)
    private String normalizedLicenseNumber;

    @Column(name = "doctor_access_desired", nullable = false)
    private Boolean doctorAccessDesired = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_sync_status", nullable = false, length = 32)
    private DoctorAccessSyncStatus accessSyncStatus = DoctorAccessSyncStatus.NOT_REQUIRED;

    @Column(name = "reason", length = 2000)
    private String reason;

    @Column(name = "current_status_since", nullable = false)
    private Instant currentStatusSince;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version")
    private Long version;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.currentStatusSince == null) {
            this.currentStatusSince = now;
        }
        if (this.status == null) {
            this.status = DoctorVerificationStatus.NOT_SUBMITTED;
        }
        if (this.doctorAccessDesired == null) {
            this.doctorAccessDesired = false;
        }
        if (this.accessSyncStatus == null) {
            this.accessSyncStatus = DoctorAccessSyncStatus.NOT_REQUIRED;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}