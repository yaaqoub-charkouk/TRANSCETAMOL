package transcetamol.medical.dto.treatment;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.enums.TreatmentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@AllArgsConstructor
public class TreatmentResponse {

    private UUID id;

    private String title;

    private String description;

    private TreatmentStatus status;

    private String currentInstructions;

    private UUID    diagnosisId;

    private String diagnosisLabel;

    private LocalDate startDate;

    private LocalDate endDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}