package transcetamol.medical.dto.consultation;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.enums.ConsultationMode;
import transcetamol.medical.enums.ConsultationStatus;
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