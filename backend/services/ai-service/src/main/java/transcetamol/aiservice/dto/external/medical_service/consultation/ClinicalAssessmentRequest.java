package transcetamol.aiservice.dto.external.medical_service.consultation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;



@Getter
@Setter
@NoArgsConstructor
public class ClinicalAssessmentRequest {

    private String subjectiveNotes;

    private String objectiveFindings;

    private String assessmentSummary;
}