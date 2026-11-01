package trancetamol.appointment.dto.response;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record WeeklyAvailabilityResponse(
        DayOfWeek       dayOfWeek,
        LocalTime       startTime,
        LocalTime       endTime
) {
}
