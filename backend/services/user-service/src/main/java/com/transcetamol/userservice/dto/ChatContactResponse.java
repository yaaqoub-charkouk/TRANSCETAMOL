package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.ChatRelationship;
import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import java.util.UUID;

public record ChatContactResponse(
        UUID userId,
        String firstName,
        String lastName,
        UUID profilePictureId,
        ChatRelationship relationship) {

    public ChatContactResponse(UUID userId, String firstName, String lastName,
                               UUID profilePictureId, DoctorPatientStatus careStatus) {
        this(userId, firstName, lastName, profilePictureId,
                careStatus == DoctorPatientStatus.ACTIVE ? ChatRelationship.CARE_TEAM : ChatRelationship.FRIEND);
    }
}
