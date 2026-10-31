package trancetamol.appointment.dto.request;

import trancetamol.appointment.enums.AvailabilityExceptionType;

import java.time.LocalDate;
import java.time.LocalTime;

public record AvailabilityExceptionsRequest(
        LocalDate                   exceptionDate,
        AvailabilityExceptionType   type,
        LocalTime                   startTime,
        LocalTime                   endTime,
        String                      reason) {
}