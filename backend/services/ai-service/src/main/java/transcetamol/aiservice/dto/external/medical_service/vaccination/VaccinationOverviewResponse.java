package transcetamol.aiservice.dto.external.medical_service.vaccination;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;



@Getter
@AllArgsConstructor
public class VaccinationOverviewResponse {
    private UUID id;
    private String vaccineName;
    private LocalDate nextDueDate;
}