package trancetamol.registration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdminAccessRequest(
        @NotNull Boolean enabled,
        @NotBlank String reason
) {}