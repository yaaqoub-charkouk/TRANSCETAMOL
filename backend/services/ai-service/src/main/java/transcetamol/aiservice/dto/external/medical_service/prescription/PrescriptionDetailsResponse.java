package transcetamol.aiservice.dto.external.medical_service.prescription;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.enums.external.medical_service.PrescriptionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;




@Getter
@AllArgsConstructor
public class PrescriptionDetailsResponse {

    private UUID id;

    private PrescriptionStatus status;

    private String generalInstructions;

    private LocalDate validUntil;

    private List<PrescriptionItemResponse> items;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}