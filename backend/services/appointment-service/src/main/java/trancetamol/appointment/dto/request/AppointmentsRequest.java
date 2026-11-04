package trancetamol.appointment.dto.request;

import trancetamol.appointment.enums.AppointmentStatus;
import trancetamol.appointment.enums.CancellationReason;

import java.util.UUID;

public record AppointmentsRequest(
        UUID    slotId,
        UUID    doctorId,
        UUID    patientId,
        AppointmentStatus status,
        CancellationReason reason) {
}
