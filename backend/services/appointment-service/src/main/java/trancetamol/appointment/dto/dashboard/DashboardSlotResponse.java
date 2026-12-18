package trancetamol.appointment.dto.dashboard;

import java.time.LocalDateTime;
import trancetamol.appointment.enums.AppointmentMode;

public record DashboardSlotResponse(
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        AppointmentMode mode
) {}