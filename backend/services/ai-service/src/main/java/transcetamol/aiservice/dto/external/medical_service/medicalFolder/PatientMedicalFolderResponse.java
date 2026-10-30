package transcetamol.medical.dto.medicalFolder;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.enums.BloodType;
import transcetamol.medical.enums.MedicalFolderStatus;
import transcetamol.medical.enums.RhFactor;

import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@AllArgsConstructor
public class PatientMedicalFolderResponse {

    private UUID id;

    private UUID patientId;

    private BloodType bloodType;

    private RhFactor rhFactor;

    private MedicalFolderStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}


