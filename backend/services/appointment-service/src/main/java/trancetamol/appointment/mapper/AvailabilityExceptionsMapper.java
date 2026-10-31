package trancetamol.appointment.mapper;

import org.springframework.stereotype.Component;
import trancetamol.appointment.dto.request.AvailabilityExceptionsRequest;
import trancetamol.appointment.dto.response.AvailabilityExceptionsResponse;
import trancetamol.appointment.entity.AvailabilityExceptions;

import java.util.UUID;

@Component
public class AvailabilityExceptionsMapper {

    public AvailabilityExceptions toEntity(UUID doctorId, AvailabilityExceptionsRequest availabilityExceptionRequest){

        return new AvailabilityExceptions(
                doctorId,
                availabilityExceptionRequest.exceptionDate(),
                availabilityExceptionRequest.type(),
                availabilityExceptionRequest.startTime(),
                availabilityExceptionRequest.endTime(),
                availabilityExceptionRequest.reason());
    }

    public AvailabilityExceptionsResponse toResponse(AvailabilityExceptions availabilityExceptions){

        return new AvailabilityExceptionsResponse(
                availabilityExceptions.getExceptionDate(),
                availabilityExceptions.getType(),
                availabilityExceptions.getStartTime(),
                availabilityExceptions.getEndTime(),
                availabilityExceptions.getReason());
    }
}
