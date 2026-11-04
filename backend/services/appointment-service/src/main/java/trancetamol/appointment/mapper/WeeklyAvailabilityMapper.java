package trancetamol.appointment.mapper;

import org.springframework.stereotype.Component;
import trancetamol.appointment.dto.request.WeeklyAvailabilityRequest;
import trancetamol.appointment.dto.response.WeeklyAvailabilityResponse;
import trancetamol.appointment.entity.WeeklyAvailability;

import java.util.UUID;

@Component
public class WeeklyAvailabilityMapper {

    public WeeklyAvailability toEntity(UUID doctorId, WeeklyAvailabilityRequest weeklyAvailabilityRequest){

        return new WeeklyAvailability(doctorId,
                weeklyAvailabilityRequest.dayOfWeek(),
                weeklyAvailabilityRequest.startTime(),
                weeklyAvailabilityRequest.endTime());

    }

    public WeeklyAvailabilityResponse toResponse(WeeklyAvailability weeklyAvailability){

        return new WeeklyAvailabilityResponse(

                weeklyAvailability.getDayOfWeek(),
                weeklyAvailability.getStartTime(),
                weeklyAvailability.getEndTime());

    }
}
