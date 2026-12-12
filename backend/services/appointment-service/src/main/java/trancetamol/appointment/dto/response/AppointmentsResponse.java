package trancetamol.appointment.dto.response;

import trancetamol.appointment.enums.AppointmentMode;
import trancetamol.appointment.enums.AppointmentStatus;

import java.time.Instant;
import java.util.UUID;

public record AppointmentsResponse(
        UUID id,
        UUID doctorId,
        UUID patientId,
        UUID slotId,
        Instant startsAt,
        Instant endsAt,
        AppointmentMode mode,
        AppointmentStatus status
) {}