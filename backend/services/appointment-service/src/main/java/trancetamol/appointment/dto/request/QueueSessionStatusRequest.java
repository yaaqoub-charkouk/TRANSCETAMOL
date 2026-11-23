package trancetamol.appointment.dto.request;

import jakarta.validation.constraints.NotNull;
import trancetamol.appointment.enums.QueueSessionStatus;

public record QueueSessionStatusRequest(
        @NotNull QueueSessionStatus status
) {}