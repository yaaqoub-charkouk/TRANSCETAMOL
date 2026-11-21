package transcetamol.aiservice.dto.external.medical_service.consultation;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import transcetamol.aiservice.enums.external.medical_service.DiagnosisStatus;
import transcetamol.aiservice.enums.external.medical_service.SeverityLevel;


@Getter
@Setter
@NoArgsConstructor
public class CreateDiagnosisRequest {

    private String code;

    @NotBlank
    private String label;

    private String description;

    @NotNull
    private DiagnosisStatus status;

    private SeverityLevel severity;

    @NotNull
    private Boolean primary;
}
