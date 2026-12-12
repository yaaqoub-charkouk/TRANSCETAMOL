package trancetamol.appointment.dto.request;

import jakarta.validation.constraints.NotNull;
import trancetamol.appointment.enums.AppointmentMode;

import java.util.UUID;

public record AppointmentRequest(
        @NotNull UUID slotId,
        @NotNull AppointmentMode mode
) {}