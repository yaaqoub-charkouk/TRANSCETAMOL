package transcetamol.aiservice.dto.external.medical_service.consultation;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.enums.external.medical_service.PrescriptionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@AllArgsConstructor
public class CreatePrescriptionResponse {

    private UUID id;
    private PrescriptionStatus status;
    private String generalInstructions;
    private LocalDate validUntil;
    private LocalDateTime createdAt;
}