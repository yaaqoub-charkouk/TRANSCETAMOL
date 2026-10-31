package transcetamol.aiservice.dto.external.medical_service.external.user_service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.enums.external.medical_service.external.user_service.ConsultationMode;

import java.util.UUID;


@Getter
@AllArgsConstructor
public class DoctorPublicResponse {

    private UUID id;
    private UUID userId;
    private String firstName;
    private String lastName;
    private String specialtyName;
    private Integer yearsExperience;
    private String biography;
    private String officeAddress;
    private ConsultationMode consultationMode;
    private UUID profilePictureId;


}
