package transcetamol.medical.services;


import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import transcetamol.medical.clients.UserServiceClient;
import transcetamol.medical.dto.allergy.AllergyResponse;
import transcetamol.medical.dto.consultation.ConsultationResponse;
import transcetamol.medical.dto.external.user_service.DoctorSummaryBatchRequest;
import transcetamol.medical.dto.external.user_service.DoctorSummaryResponse;
import transcetamol.medical.dto.medicalFolder.PatientMedicalFolderResponse;
import transcetamol.medical.dto.treatment.TreatmentResponse;
import transcetamol.medical.exceptions.MedicalFolderNotFoundException;
import transcetamol.medical.models.Allergy;
import transcetamol.medical.models.Consultation;
import transcetamol.medical.models.MedicalFolder;
import transcetamol.medical.models.Treatment;
import transcetamol.medical.repositories.AllergyRepository;
import transcetamol.medical.repositories.ConsultationRepository;
import transcetamol.medical.repositories.MedicalFolderRepository;
import org.springframework.data.domain.Pageable;
import transcetamol.medical.repositories.TreatmentRepository;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


@RequiredArgsConstructor
@Service
public class MedicalFolderService {

    private final UserServiceClient         userServiceClient; // Bean for RestClient

    // repositories
    private final   MedicalFolderRepository     medicalFolderRepository;
    private final   ConsultationRepository      consultationRepository;
    private final   TreatmentRepository         treatmentRepository;
    private final   AllergyRepository           allergyRepository;


//    public MedicalFolderService(MedicalFolderRepository medicalFolderRepository
//                                , ConsultationRepository consultationRepository) {
//        this.medicalFolderRepository = medicalFolderRepository;
//        this.consultationRepository = consultationRepository;
//    }

    // for each registered patient . a medical folder should be created for him CHANGES
    public PatientMedicalFolderResponse getPatientMedicalFolder(UUID patientId)
    {
        MedicalFolder medicalFolder = medicalFolderRepository
                .findByPatientId(patientId)
                .orElseThrow(() -> new MedicalFolderNotFoundException()); // orElseThrow is an Optional class method


        return new PatientMedicalFolderResponse(
                medicalFolder.getBloodType(),
                medicalFolder.getRhFactor(),
                medicalFolder.getStatus(),
                medicalFolder.getCreatedAt(),
                medicalFolder.getUpdatedAt()
        );
    }


    public Page<ConsultationResponse> getPatientConsultations(UUID patientId, Pageable pageable)
    {
        // i need to retrieve a page of consultation from database
        Page<Consultation>  consultations =
                consultationRepository.findByMedicalFolderPatientId(
                        patientId,
                        pageable
                );

        Set<UUID> doctorIds = consultations.stream()
                .map(Consultation::getDoctorId)
                .collect(Collectors.toSet()); // instead of traverse consultations page and adding doctorId to set;

        // send request to user service to get those doctors info .
        // build the Page<ConsultationResponse>

        List<DoctorSummaryResponse> doctorSummaryResponses =
                userServiceClient.getDoctorSummaries(
                        new DoctorSummaryBatchRequest(doctorIds)
                );

        // the map is just to link each summaryResponse with it doctor id
        Map<UUID, DoctorSummaryResponse> doctorsById =
                doctorSummaryResponses.stream()
                        .collect(Collectors.toMap(
                                DoctorSummaryResponse::getId,
                                doctor -> doctor
                        ));

        return consultations.map(consultation ->
                new ConsultationResponse(
                        consultation.getId(),
                        doctorsById.get(consultation.getDoctorId()),
                        consultation.getStatus(),
                        consultation.getChiefComplaint(),
                        consultation.getStartedAt(),
                        consultation.getClosedAt()
                )
        );
    }



    public Page<TreatmentResponse>  getPatientTreatments(
            UUID        patientId,
            Pageable    pageable
    ) {

        Page<Treatment> treatments =
                treatmentRepository.findByMedicalFolderPatientId(
                        patientId,
                        pageable
                );

        return treatments.map(treatment ->
                new TreatmentResponse(
                        treatment.getId(),
                        treatment.getTitle(),
                        treatment.getDescription(),
                        treatment.getStatus(),
                        treatment.getStartDate(),
                        treatment.getEndDate(),
                        treatment.getCurrentInstructions(),
                        treatment.getDiagnosis() != null
                                ? treatment.getDiagnosis().getLabel()
                                : null,
                        treatment.getCreatedAt(),
                        treatment.getUpdatedAt()
                )
        );

    }


    public Page<AllergyResponse>    getPatientAllergies(
            UUID    patientId,
            Pageable pageable
    ) {

        Page<Allergy>   allergies =
                allergyRepository.findByMedicalFolderPatientId(
                        patientId,
                        pageable
                );

        return allergies.map(allergy ->
                new AllergyResponse(
                        allergy.getId(),
                        allergy.getAllergen(),
                        allergy.getAllergyType(),
                        allergy.getReaction(),
                        allergy.getSeverity(),
                        allergy.getClinicalStatus(),
                        allergy.getVerificationStatus(),
                        allergy.getDiscoveredAt(),
                        allergy.getNotes()
                ));


    }


}


















