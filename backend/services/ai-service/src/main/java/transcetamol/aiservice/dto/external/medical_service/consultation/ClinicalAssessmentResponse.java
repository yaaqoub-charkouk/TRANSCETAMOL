package transcetamol.aiservice.dto.external.medical_service.consultation;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;



@Getter
@AllArgsConstructor
public class ClinicalAssessmentResponse {

    private UUID id;

    private String subjectiveNotes;

    private String objectiveFindings;

    private String assessmentSummary;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}