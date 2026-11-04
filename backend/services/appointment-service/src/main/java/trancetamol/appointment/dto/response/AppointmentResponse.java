package trancetamol.appointment.dto.response;

import trancetamol.appointment.enums.AppointmentStatus;
import trancetamol.appointment.enums.CancellationReason;

import java.util.UUID;

public record AppointmentResponse(
        UUID    slotId,
        UUID    doctorId,
        UUID    patientId,
        AppointmentStatus status,
        CancellationReason reason) {
}