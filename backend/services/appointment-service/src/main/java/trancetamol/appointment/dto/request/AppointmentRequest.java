package trancetamol.appointment.dto.request;

import jakarta.validation.constraints.NotNull;
import trancetamol.appointment.enums.AppointmentMode;

import java.util.UUID;

public record AppointmentRequest(
        @NotNull(message = "Slot ID is required")
        UUID slotId,

        @NotNull(message = "Appointment mode is required")
        AppointmentMode mode,

        UUID childId
) {}