package transcetamol.medical.dto.consultation;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class UpdatePrescriptionRequest {

    private String generalInstructions;
    private LocalDate validUntil;

    // An explicit null clears a field. An omitted field stays unchanged.
    private boolean instructionsProvided;
    private boolean validUntilProvided;

    public void setGeneralInstructions(String generalInstructions) {
        this.generalInstructions = generalInstructions;
        this.instructionsProvided = true;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
        this.validUntilProvided = true;
    }
}
