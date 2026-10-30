package transcetamol.medical.dto.diagnosis;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.enums.DiagnosisStatus;
import transcetamol.medical.enums.SeverityLevel;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class DiagnosisResponse {

    private UUID id;

    private String code;

    private boolean primary;

    private String label;

    private String description;

    private DiagnosisStatus status;

    private SeverityLevel severity;

    private LocalDateTime createdAt;
}