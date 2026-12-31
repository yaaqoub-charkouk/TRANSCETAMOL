package transcetamol.medical.dto.consultation;

import transcetamol.medical.enums.ConsultationMode;
import transcetamol.medical.enums.ConsultationStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record DoctorConsultationResponse(
        UUID id,
        Patient patient,
        ConsultationStatus status,
        ConsultationMode mode,
        LocalDateTime startedAt,
        LocalDateTime closedAt
) {
    public record Patient(UUID id, String firstName, String lastName, UUID profilePictureId) {}
}
