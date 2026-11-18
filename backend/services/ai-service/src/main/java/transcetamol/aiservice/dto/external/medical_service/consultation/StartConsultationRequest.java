package transcetamol.aiservice.dto.external.medical_service.consultation;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import transcetamol.aiservice.enums.external.medical_service.ConsultationMode;

import java.util.UUID;

@Getter
@Setter
public class StartConsultationRequest {

    @NotNull
    private UUID patientId;

    @NotNull
    private ConsultationMode mode;
}