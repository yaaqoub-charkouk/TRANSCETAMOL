package transcetamol.medical.dto.consultation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.enums.DiagnosisStatus;
import transcetamol.medical.enums.SeverityLevel;

import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@AllArgsConstructor
public class CreateDiagnosisResponse {

    private UUID id;

    private String code;

    private String label;

    private String description;

    private DiagnosisStatus status;

    private SeverityLevel severity;

    private boolean primary;

    private LocalDateTime createdAt;
}