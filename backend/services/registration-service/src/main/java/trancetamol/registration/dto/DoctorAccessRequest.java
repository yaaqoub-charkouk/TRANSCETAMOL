package trancetamol.registration.dto;

import jakarta.validation.constraints.NotNull;

public record DoctorAccessRequest(
        @NotNull Boolean desiredAccess
) {}