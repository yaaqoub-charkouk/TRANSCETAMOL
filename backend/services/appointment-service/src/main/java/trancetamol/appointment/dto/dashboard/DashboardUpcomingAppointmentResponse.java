package trancetamol.appointment.dto.dashboard;

import java.time.LocalDateTime;
import java.util.UUID;
import trancetamol.appointment.enums.*;

public record DashboardUpcomingAppointmentResponse(
        UUID appointmentId,
        UUID doctorId,
        LocalDateTime scheduledStart,
        LocalDateTime scheduledEnd,
        AppointmentMode mode,
        AppointmentStatus status
) {}