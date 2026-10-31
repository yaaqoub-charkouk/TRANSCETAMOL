package transcetamol.aiservice.dto.external.medical_service.medicalReport;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.enums.external.medical_service.MedicalReportType;

import java.time.LocalDateTime;
import java.util.UUID;




@Getter
@AllArgsConstructor
public class MedicalReportResponse {

    private UUID id;

    private String originalFileName;

    private String contentType;

    private MedicalReportType documentType;

    private String title;

    private String description;

    private UUID fileId;

    private LocalDateTime createdAt;
}
