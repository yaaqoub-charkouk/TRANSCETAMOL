package transcetamol.medical.dto.consultation;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import transcetamol.medical.enums.ConsultationMode;

import java.util.UUID;

@Getter
@Setter
public class StartConsultationRequest {

    @NotNull
    private UUID patientId;

    @NotNull
    private ConsultationMode mode;
}