package transcetamol.aiservice.dto.external.medical_service.consultation;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import transcetamol.aiservice.enums.external.medical_service.DiagnosisStatus;
import transcetamol.aiservice.enums.external.medical_service.SeverityLevel;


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