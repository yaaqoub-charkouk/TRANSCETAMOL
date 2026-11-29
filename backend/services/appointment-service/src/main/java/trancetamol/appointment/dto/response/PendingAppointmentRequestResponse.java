package trancetamol.appointment.dto.response;

import trancetamol.appointment.enums.*;
import java.time.Instant;
import java.util.UUID;

public record PendingAppointmentRequestResponse(
        UUID requestId,
        UUID doctorId,
        UUID patientId,
        AppointmentRequestType type,
        AppointmentRequestStatus status,
        UUID requestedSlotId,
        Instant requestedStart,
        Instant requestedEnd,
        AppointmentMode mode,
        UUID alternativeSlotId,
        Instant alternativeStart,
        Instant alternativeEnd,
        Instant expiresAt,
        UUID originalAppointmentId
) {}