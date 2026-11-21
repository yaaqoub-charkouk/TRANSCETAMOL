package trancetamol.appointment.dto.response;

import trancetamol.appointment.enums.SlotStatus;

import java.time.Instant;
import java.util.UUID;

public record SlotsResponse(
        UUID        id,
        UUID        doctorId,
                            Instant     startTime,
                            Instant     endTime,
                            SlotStatus  status) {
}
