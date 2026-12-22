package transcetamol.medical.dto.vaccination;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import transcetamol.medical.enums.VaccinationStatus;

import java.time.LocalDate;

@Getter
@Setter
public class UpsertVaccinationRequest {

    @NotBlank
    private String vaccineName;

    @Positive
    private Integer doseNumber;

    private LocalDate administrationDate;

    private LocalDate nextDueDate;

    @NotNull
    private VaccinationStatus status;

    private String notes;
}
