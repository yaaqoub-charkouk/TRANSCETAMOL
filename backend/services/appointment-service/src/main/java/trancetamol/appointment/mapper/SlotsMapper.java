package trancetamol.appointment.mapper;


import org.springframework.stereotype.Component;
import trancetamol.appointment.dto.request.SlotsRequest;
import trancetamol.appointment.entity.Slots;

@Component
public class SlotsMapper {

    public Slots toEntity(SlotsRequest slotsRequest){
        return new Slots(
                slotsRequest.doctorId(),
                slotsRequest.startTime(),
                slotsRequest.endTime(),
                slotsRequest.status());

    }
}
