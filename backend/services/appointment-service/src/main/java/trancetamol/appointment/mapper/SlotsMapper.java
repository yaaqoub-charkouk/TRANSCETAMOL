package trancetamol.appointment.mapper;


import org.springframework.stereotype.Component;
import trancetamol.appointment.dto.request.SlotsRequest;
import trancetamol.appointment.dto.response.SlotsResponse;
import trancetamol.appointment.entity.Slots;

@Component
public class SlotsMapper {

    public Slots toEntity(SlotsRequest slotsRequest){
        return new Slots(
                slotsRequest.doctorId(),
                slotsRequest.startTime(),
                slotsRequest.endTime());

    }

    public SlotsResponse toResponse(Slots slots){
        return new SlotsResponse(
                slots.getId(),
                slots.getDoctorId(),
                slots.getStartTime(),
                slots.getEndTime(),
                slots.getStatus());

    }
}
