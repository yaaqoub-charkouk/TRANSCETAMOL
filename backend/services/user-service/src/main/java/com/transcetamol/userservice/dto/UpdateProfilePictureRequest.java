package com.transcetamol.userservice.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record UpdateProfilePictureRequest(@NotNull UUID profilePictureId) {}
