package transcetamol.medical.dto.treatment;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.enums.TreatmentStatus;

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