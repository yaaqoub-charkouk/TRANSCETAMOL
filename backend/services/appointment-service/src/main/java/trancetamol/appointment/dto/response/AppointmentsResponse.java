package trancetamol.appointment.dto.response;

import trancetamol.appointment.enums.AppointmentStatus;
import trancetamol.appointment.enums.AttendanceIntent;

import java.time.Instant;
import java.util.UUID;

public record AppointmentsResponse(
        UUID id,
        UUID doctorId,
        UUID patientId,
        UUID slotId,
        Instant startsAt,
        Instant endsAt,
        AppointmentStatus status,
        AttendanceIntent attendanceIntent,
        Instant attendanceRespondedAt
) {}