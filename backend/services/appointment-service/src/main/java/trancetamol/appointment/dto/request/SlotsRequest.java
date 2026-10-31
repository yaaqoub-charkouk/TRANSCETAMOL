package trancetamol.appointment.dto.request;


import trancetamol.appointment.enums.SlotStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record SlotsRequest(UUID             doctorId,
                           LocalDateTime    startTime,
                           LocalDateTime    endTime,
                           SlotStatus       status) {


}
