package transcetamol.medical.dto.vaccination;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.enums.VaccinationStatus;

import java.time.LocalDate;
import java.util.UUID;



@Getter
@AllArgsConstructor
public class VaccinationResponse {

    private UUID id;

    private String vaccineName;

    private Integer doseNumber;

    private LocalDate administrationDate;

    private LocalDate nextDueDate;

    private VaccinationStatus status;

    private String notes;
}