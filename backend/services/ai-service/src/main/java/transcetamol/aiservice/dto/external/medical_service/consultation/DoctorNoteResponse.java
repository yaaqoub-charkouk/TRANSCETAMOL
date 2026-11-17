package transcetamol.aiservice.dto.external.medical_service.consultation;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;



@Getter
@AllArgsConstructor
public class DoctorNoteResponse {

    private UUID id;

    private String content;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}