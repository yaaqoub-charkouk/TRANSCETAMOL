package trancetamol.appointment.dto.dashboard;

import java.time.LocalDateTime;
import java.util.UUID;
import trancetamol.appointment.enums.*;

public record DashboardPendingRequestResponse(
        UUID requestId,
        AppointmentRequestType type,
        UUID doctorId,
        AppointmentRequestStatus status,
        DashboardSlotResponse requestedSlot,
        DashboardSlotResponse alternativeSlot,
        LocalDateTime expiresAt,
        UUID originalAppointmentId
) {}