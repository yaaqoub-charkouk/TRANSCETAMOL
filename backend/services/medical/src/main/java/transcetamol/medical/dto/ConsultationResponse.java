package transcetamol.medical.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.enums.ConsultationStatus;

import java.time.LocalDateTime;
import java.util.UUID;


@AllArgsConstructor
@Getter
public class ConsultationResponse {

    private UUID id; // needed when the frontend

    private DoctorSummaryResponse doctor;

    private ConsultationStatus status;

    private String chiefComplaint;

    private LocalDateTime startedAt;

    private LocalDateTime closedAt;


}
