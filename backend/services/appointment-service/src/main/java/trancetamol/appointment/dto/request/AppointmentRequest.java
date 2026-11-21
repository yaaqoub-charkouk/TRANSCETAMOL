package trancetamol.appointment.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AppointmentRequest(
        @NotNull UUID slotId
) {}
