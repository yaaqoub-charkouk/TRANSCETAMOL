package transcetamol.medical.dto.consultation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.dto.diagnosis.DiagnosisResponse;
import transcetamol.medical.dto.external.user_service.DoctorSummaryResponse;
import transcetamol.medical.dto.external.user_service.UserSummaryResponse;
import transcetamol.medical.dto.prescription.PrescriptionDetailsResponse;
import transcetamol.medical.enums.ConsultationMode;
import transcetamol.medical.enums.ConsultationStatus;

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