package transcetamol.medical.dto.consultation;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import transcetamol.medical.enums.DiagnosisStatus;
import transcetamol.medical.enums.SeverityLevel;


@Getter
@Setter
@NoArgsConstructor
public class UpdateDiagnosisRequest {

    private String code;
    private String label;
    private String description;
    private DiagnosisStatus status;
    private SeverityLevel severity;
    private Boolean primary;
}