package transcetamol.aiservice.dto.external.medical_service.medicalFolder;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.enums.external.medical_service.BloodType;
import transcetamol.aiservice.enums.external.medical_service.MedicalFolderStatus;
import transcetamol.aiservice.enums.external.medical_service.RhFactor;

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


