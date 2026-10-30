package transcetamol.medical.dto.consultation;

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