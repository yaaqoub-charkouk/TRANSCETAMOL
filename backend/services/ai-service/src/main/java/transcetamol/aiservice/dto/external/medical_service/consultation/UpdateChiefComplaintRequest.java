package transcetamol.aiservice.dto.external.medical_service.consultation;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class UpdateChiefComplaintRequest {

    @NotBlank
    private String chiefComplaint;
}