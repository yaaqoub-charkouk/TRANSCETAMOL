package trancetamol.appointment.dto.request;


import java.time.DayOfWeek;
import java.time.LocalTime;

public record WeeklyAvailabilityRequest(
        DayOfWeek       dayOfWeek,
        LocalTime       startTime,
        LocalTime       endTime
) {
}
