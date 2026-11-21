package transcetamol.aiservice.dto.external.medical_service.consultation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.aiservice.dto.external.medical_service.diagnosis.DiagnosisResponse;
import transcetamol.aiservice.dto.external.medical_service.external.user_service.DoctorSummaryResponse;
import transcetamol.aiservice.dto.external.medical_service.external.user_service.UserSummaryResponse;
import transcetamol.aiservice.dto.external.medical_service.prescription.PrescriptionDetailsResponse;
import transcetamol.aiservice.enums.external.medical_service.ConsultationMode;
import transcetamol.aiservice.enums.external.medical_service.ConsultationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class ConsultationDetailsResponse {

    private UUID id;

//    private UUID patientId; // in patient.id

    private DoctorSummaryResponse doctor;

    private UserSummaryResponse patient;

    private ConsultationStatus status;

    private ConsultationMode mode;

    private String chiefComplaint;

    private ClinicalAssessmentResponse clinicalAssessment;

    private List<DiagnosisResponse> diagnoses;

    private DoctorNoteResponse doctorNote;

    private PrescriptionDetailsResponse prescription;

    private LocalDateTime startedAt;

    private LocalDateTime closedAt;
}