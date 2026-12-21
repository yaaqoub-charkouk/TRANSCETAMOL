package com.transcetamol.userservice.dto;
import jakarta.validation.constraints.*;
import java.util.UUID;
public final class CareDtos {
    private CareDtos() {}
    public record Appointment(@NotNull UUID doctorId, @NotNull UUID patientId,
            @NotNull Boolean grantsAccess, @NotNull @PositiveOrZero Long version) {}
    public record Consultation(@NotNull UUID doctorId, @NotNull UUID patientId) {}
}
