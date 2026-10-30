package transcetamol.medical.dto.prescription;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.dto.external.user_service.DoctorSummaryResponse;
import transcetamol.medical.enums.PrescriptionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;




@Getter
@AllArgsConstructor
public class PrescriptionResponse {

    private UUID id;

    private UUID consultationId;

    private DoctorSummaryResponse doctor;

    private PrescriptionStatus status;
    
    private String generalInstructions;

    private LocalDate validUntil;

    // TODO: add daysLeft .

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
