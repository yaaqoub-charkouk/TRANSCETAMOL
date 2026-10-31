package transcetamol.aiservice.dto.external.medical_service.diagnosis;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.enums.external.medical_service.DiagnosisStatus;
import transcetamol.aiservice.enums.external.medical_service.SeverityLevel;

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