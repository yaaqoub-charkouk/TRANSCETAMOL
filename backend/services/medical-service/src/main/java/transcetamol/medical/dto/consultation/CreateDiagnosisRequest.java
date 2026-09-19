package transcetamol.medical.dto.consultation;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import transcetamol.medical.enums.DiagnosisStatus;
import transcetamol.medical.enums.SeverityLevel;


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
