package transcetamol.aiservice.dto.external.medical_service.consultation;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.dto.external.medical_service.external.user_service.DoctorSummaryResponse;
import transcetamol.aiservice.enums.external.medical_service.ConsultationMode;
import transcetamol.aiservice.enums.external.medical_service.ConsultationStatus;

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
