package transcetamol.aiservice.dto.external.medical_service.consultation;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class CreatePrescriptionRequest {

    private String generalInstructions;
    private LocalDate validUntil;
}