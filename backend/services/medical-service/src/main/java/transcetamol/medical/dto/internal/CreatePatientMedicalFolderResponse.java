package transcetamol.medical.dto.internal;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;



@Getter
@AllArgsConstructor
public class CreatePatientMedicalFolderResponse {

    private UUID medicalFolderId;
    private UUID patientId;
}