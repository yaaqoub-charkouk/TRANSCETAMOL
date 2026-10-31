package transcetamol.aiservice.dto.external.medical_service.consultation;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.enums.external.medical_service.ConsultationMode;
import transcetamol.aiservice.enums.external.medical_service.ConsultationStatus;
import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@AllArgsConstructor
public class StartConsultationResponse {

    private UUID id;
    private ConsultationStatus status;
    private ConsultationMode mode;
    private LocalDateTime startedAt;
}