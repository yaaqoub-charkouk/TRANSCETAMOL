package transcetamol.medical.dto.consultation;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.enums.PrescriptionStatus;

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