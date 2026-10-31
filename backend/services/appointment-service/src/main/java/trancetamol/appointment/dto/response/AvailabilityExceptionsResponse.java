package trancetamol.appointment.dto.response;

import trancetamol.appointment.enums.AvailabilityExceptionType;

import java.time.LocalDate;
import java.time.LocalTime;

public record AvailabilityExceptionsResponse(
        LocalDate                   exceptionDate,
        AvailabilityExceptionType   type,
        LocalTime                   startTime,
        LocalTime                   endTime,
        String                      reason) {
}
