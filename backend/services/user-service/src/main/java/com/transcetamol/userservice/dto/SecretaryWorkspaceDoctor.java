package com.transcetamol.userservice.dto;

import java.util.UUID;

public record SecretaryWorkspaceDoctor(UUID doctorId, String firstName, String lastName,
                                       String specialtyName, UUID profilePictureId) {
}
