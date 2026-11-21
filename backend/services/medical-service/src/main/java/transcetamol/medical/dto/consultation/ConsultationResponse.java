package transcetamol.medical.dto.consultation;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.dto.external.user_service.DoctorSummaryResponse;
import transcetamol.medical.enums.ConsultationMode;
import transcetamol.medical.enums.ConsultationStatus;

import java.time.LocalDateTime;
import java.util.UUID;


@AllArgsConstructor
@Getter
public class ConsultationResponse {

    private UUID id; // needed when the frontend

    private DoctorSummaryResponse doctor;

    private ConsultationStatus status;

    private ConsultationMode mode;

    private String chiefComplaint;

    private LocalDateTime startedAt;

    private LocalDateTime closedAt;

}
