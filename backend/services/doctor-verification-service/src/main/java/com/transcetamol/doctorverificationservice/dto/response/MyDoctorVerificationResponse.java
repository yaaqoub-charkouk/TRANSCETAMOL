package com.transcetamol.doctorverificationservice.dto.response;

import com.transcetamol.doctorverificationservice.models.enums.DoctorAccessSyncStatus;
import com.transcetamol.doctorverificationservice.models.enums.DoctorVerificationStatus;
import com.transcetamol.doctorverificationservice.models.enums.VerificationApplicationStatus;
import com.transcetamol.doctorverificationservice.models.enums.VerificationDocumentType;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;
import java.util.UUID;

@Getter
@Builder
public class MyDoctorVerificationResponse {

    private UUID doctorUserId;
    private DoctorVerificationStatus verificationStatus;
    private DoctorAccessSyncStatus accessSyncStatus;
    private boolean canUseDoctorFeatures;
    private UUID openCaseId;
    private UUID currentApplicationId;
    private VerificationApplicationStatus currentApplicationStatus;
    private Set<VerificationDocumentType> missingDocumentTypes;
    private Set<String> allowedActions;
}