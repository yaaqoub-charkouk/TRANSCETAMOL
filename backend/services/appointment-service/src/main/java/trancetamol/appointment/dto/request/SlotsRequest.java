package trancetamol.appointment.dto.request;


import trancetamol.appointment.enums.SlotStatus;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

public record SlotsRequest(UUID         doctorId,
                           Instant      startTime,
                           Instant      endTime,
                           SlotStatus   status) {


}
