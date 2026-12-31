package com.transcetamol.doctorverificationservice.dto.response;

import com.transcetamol.doctorverificationservice.models.enums.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VerificationDashboard(
        Instant generatedAt,
        long submittedCount, long underReviewCount, long changesRequestedCount,
        long approvedCount, long rejectedCount, long accessSyncFailedCount,
        List<PendingApplication> pendingApplications,
        List<RecentDecision> recentDecisions,
        List<SyncFailure> accessSynchronizationFailures) {

    public record PendingApplication(UUID applicationId, ProfessionalCategory professionalCategory,
                                     VerificationApplicationStatus status, Instant submittedAt, String doctorName, UUID doctorUserId) {}
    public record RecentDecision(UUID applicationId, VerificationDecision decision, Instant reviewedAt, String doctorName) {}
    public record SyncFailure(UUID doctorUserId, DoctorAccessSyncStatus accessSyncStatus, Instant updatedAt, String doctorName) {}
}
