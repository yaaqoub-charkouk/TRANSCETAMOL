package com.transcetamol.doctorverificationservice.dto.response;

import com.transcetamol.doctorverificationservice.models.enums.DoctorAccessSyncStatus;
import com.transcetamol.doctorverificationservice.models.enums.DoctorVerificationStatus;
import com.transcetamol.doctorverificationservice.models.enums.VerificationDecision;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class DoctorVerificationResponse {

    private UUID doctorUserId;
    private String doctorName;
    private DoctorVerificationStatus status;
    private UUID approvedApplicationId;
    private boolean doctorAccessDesired;
    private DoctorAccessSyncStatus accessSyncStatus;
    private boolean canUseDoctorFeatures;
    private String reason;
    private Instant currentStatusSince;
    private Instant createdAt;
    private Instant updatedAt;
    private List<HistoryEntry> history;

    @Getter
    @Builder
    public static class HistoryEntry {
        private DoctorVerificationStatus previousStatus;
        private DoctorVerificationStatus newStatus;
        private String actorType;
        private UUID actorUserId;
        private String reviewerName;
        private String reason;
        private UUID sourceApplicationId;
        private Instant createdAt;
    }
}
