package transcetamol.medical.services;


import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import transcetamol.medical.authorization.ConsultationAuthorizationService;
import transcetamol.medical.clients.UserServiceClient;
import transcetamol.medical.dto.consultation.ClinicalAssessmentResponse;
import transcetamol.medical.dto.consultation.ConsultationDetailsResponse;
import transcetamol.medical.dto.consultation.DoctorNoteResponse;
import transcetamol.medical.dto.diagnosis.DiagnosisResponse;
import transcetamol.medical.dto.external.user_service.DoctorPublicResponse;
import transcetamol.medical.dto.external.user_service.DoctorSummaryResponse;
import transcetamol.medical.dto.prescription.PrescriptionDetailsResponse;
import transcetamol.medical.dto.prescription.PrescriptionItemResponse;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.exceptions.ConsultationNotFoundException;
import transcetamol.medical.models.ClinicalAssessment;
import transcetamol.medical.models.Consultation;
import transcetamol.medical.models.DoctorNote;
import transcetamol.medical.models.Prescription;
import transcetamol.medical.repositories.ConsultationRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final ConsultationAuthorizationService  consultationAuthorizationService;
    private final ConsultationRepository            consultationRepository;
    private final UserServiceClient                 userServiceClient;


    public ConsultationDetailsResponse  getConsultationDetails(
            UUID    consultationId,
            UUID    userId,
            Role    role
    ) {


        Consultation consultation =
                consultationRepository.findById(consultationId)
                        .orElseThrow(() -> new ConsultationNotFoundException());

        // check if the user is authorized to access the consultation resources . or else throw access denied
        consultationAuthorizationService.authorizeRead(consultation,
                userId,
                role);

        // now i have the consultation response and an authorized user .

        // 1 - get doctor informations :
        DoctorPublicResponse doctorPublicResponse =
                userServiceClient.getDoctorPublic(
                        consultation.getDoctorId()
                );

        DoctorSummaryResponse doctor = // 1 - the doctor summary
                new DoctorSummaryResponse(
                        doctorPublicResponse.getId(),
                        doctorPublicResponse.getFirstname(),
                        doctorPublicResponse.getLastname(),
                        doctorPublicResponse.getSpecialtyName(),
                        doctorPublicResponse.getProfilePictureId()
                );

        // 2 - get clinical assessment
        ClinicalAssessment clinicalAssessment = consultation.getClinicalAssessment();

        ClinicalAssessmentResponse  clinicalAssessmentResponse = // 2 - clinical assessment
                clinicalAssessment != null ?
                new ClinicalAssessmentResponse(
                        clinicalAssessment.getId(),
                        clinicalAssessment.getSubjectiveNotes(),
                        clinicalAssessment.getObjectiveFindings(),
                        clinicalAssessment.getAssessmentSummary(),
                        clinicalAssessment.getCreatedAt(),
                        clinicalAssessment.getUpdatedAt()
                )
                : null;

        // 3 - list of diagnosis
        List<DiagnosisResponse> diagnosisResponses = // changes : need null check or initialization
                consultation.getDiagnoses()
                        .stream()
                        .map(diagnosis ->
                                new DiagnosisResponse(
                                        diagnosis.getId(),
                                        diagnosis.getLabel(),
                                        diagnosis.getDescription(),
                                        diagnosis.getStatus(),
                                        diagnosis.getSeverity(),
                                        diagnosis.getCreatedAt()
                                )
                        )
                        .toList();

        // 4 - doctor note
        DoctorNote doctorNote =
                consultation.getDoctorNote();

        DoctorNoteResponse doctorNoteResponse =
                doctorNote != null
                        ? new DoctorNoteResponse(
                        doctorNote.getId(),
                        doctorNote.getContent(),
                        doctorNote.getCreatedAt(),
                        doctorNote.getUpdatedAt()
                )
                        : null;

        // 5 - prescription
        Prescription    prescription = consultation.getPrescription();

        List<PrescriptionItemResponse> prescriptionItemResponses =
                prescription != null
                        ? prescription.getItems()
                        .stream()
                        .map(item ->
                                new PrescriptionItemResponse(
                                        item.getId(),
                                        item.getType(),
                                        item.getLabel(),
                                        item.getDetails(),
                                        item.getDosage(),
                                        item.getDosageUnit(),
                                        item.getFrequency(),
                                        item.getDuration(),
                                        item.getRoute(),
                                        item.getQuantity(),
                                        item.getInstructions(),
                                        item.getPriority(),
                                        item.getCreatedAt()
                                )
                        )
                        .toList()
                        : List.of();

        PrescriptionDetailsResponse prescriptionResponse =
                prescription != null
                        ? new PrescriptionDetailsResponse(
                        prescription.getId(),
                        prescription.getStatus(),
                        prescription.getGeneralInstructions(),
                        prescription.getValidUntil(),
                        prescriptionItemResponses,
                        prescription.getCreatedAt(),
                        prescription.getUpdatedAt()
                )
                        : null;



        return new ConsultationDetailsResponse(
                consultation.getId(),
                doctor,
                consultation.getStatus(),
                consultation.getMode(),
                consultation.getChiefComplaint(),
                clinicalAssessmentResponse,
                diagnosisResponses,
                doctorNoteResponse,
                prescriptionResponse,
                consultation.getStartedAt(),
                consultation.getClosedAt()
        );

    }


}
