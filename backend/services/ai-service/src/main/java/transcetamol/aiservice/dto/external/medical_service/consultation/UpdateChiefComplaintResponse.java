package transcetamol.medical.dto.consultation;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@AllArgsConstructor
public class UpdateChiefComplaintResponse {

    private UUID consultationId;
    private String chiefComplaint;
    private LocalDateTime updatedAt;
}