package trancetamol.appointment.dto.request;

import java.util.UUID;

public record CareAppointmentAccessRequest(
        UUID doctorId,
        UUID patientId,
        boolean grantsAccess,
        int version
) {}