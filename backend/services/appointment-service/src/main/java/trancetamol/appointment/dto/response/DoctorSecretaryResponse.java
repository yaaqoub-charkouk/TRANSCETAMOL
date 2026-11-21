package trancetamol.appointment.dto.response;


import lombok.*;

import java.util.UUID;


@Builder
public record DoctorSecretaryResponse(
        UUID doctorId,
        UUID secretaryId
)
{ }
