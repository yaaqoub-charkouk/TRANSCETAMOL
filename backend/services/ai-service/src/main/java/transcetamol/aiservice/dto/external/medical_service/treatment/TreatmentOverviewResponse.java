package transcetamol.aiservice.dto.external.medical_service.treatment;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.enums.external.medical_service.TreatmentStatus;

import java.time.LocalDate;
import java.util.UUID;



@Getter
@AllArgsConstructor
public class TreatmentOverviewResponse {

    private UUID id;

    private String title;

    private TreatmentStatus status;

    private LocalDate startDate;

    private String currentInstructions;
}