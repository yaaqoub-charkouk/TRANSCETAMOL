package transcetamol.medical.services;


import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import transcetamol.medical.clients.UserServiceClient;
import transcetamol.medical.dto.allergy.AllergyOverviewResponse;
import transcetamol.medical.dto.allergy.AllergyResponse;
import transcetamol.medical.dto.consultation.ConsultationResponse;
import transcetamol.medical.dto.external.user_service.DoctorPublicResponse;
import transcetamol.medical.dto.external.user_service.DoctorSummaryBatchRequest;
import transcetamol.medical.dto.external.user_service.DoctorSummaryResponse;
import transcetamol.medical.dto.medicalFolder.MedicalFolderOverviewResponse;
import transcetamol.medical.dto.medicalFolder.PatientMedicalFolderResponse;
import transcetamol.medical.dto.medicalReport.MedicalReportResponse;
import transcetamol.medical.dto.prescription.PrescriptionResponse;
import transcetamol.medical.dto.treatment.TreatmentOverviewResponse;
import transcetamol.medical.dto.treatment.TreatmentResponse;
import transcetamol.medical.dto.vaccination.VaccinationOverviewResponse;
import transcetamol.medical.dto.vaccination.VaccinationResponse;
import transcetamol.medical.enums.AllergyClinicalStatus;
import transcetamol.medical.enums.TreatmentStatus;
import transcetamol.medical.enums.ConsultationStatus;
import transcetamol.medical.exceptions.MedicalFolderNotFoundException;
import transcetamol.medical.models.*;
import transcetamol.medical.repositories.*;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.*;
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
    private final   VaccinationRepository       vaccinationRepository;
    private final   MedicalReportRepository     medicalReportRepository;
    private final   PrescriptionRepository      prescriptionRepository;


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
                medicalFolder.getId(),
                medicalFolder.getPatientId(),
                medicalFolder.getBloodType(),
                medicalFolder.getRhFactor(),
                medicalFolder.getStatus(),
                medicalFolder.getCreatedAt(),
                medicalFolder.getUpdatedAt()
        );
    }


    public Page<ConsultationResponse> getPatientConsultations(UUID patientId, ConsultationStatus status, Pageable pageable)
    {
        // i need to retrieve a page of consultation from database
        Page<Consultation>  consultations =
                status == null
                        ? consultationRepository.findByMedicalFolderPatientId(patientId, pageable)
                        : consultationRepository.findByMedicalFolderPatientIdAndStatus(patientId, status, pageable);

        if (consultations.isEmpty()) {
            return Page.empty(pageable);
        }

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
                        consultation.getMode(),
                        consultation.getChiefComplaint(),
                        consultation.getStartedAt(),
                        consultation.getClosedAt()
                )
        );
    }



    public Page<TreatmentResponse>  getPatientTreatments(
            UUID        patientId,
            TreatmentStatus status,
            Pageable    pageable
    ) {

        Page<Treatment> treatments =
                status == null
                        ? treatmentRepository.findByMedicalFolderPatientId(patientId, pageable)
                        : treatmentRepository.findByMedicalFolderPatientIdAndStatus(patientId, status, pageable);

        return treatments.map(treatment ->
                new TreatmentResponse(
                        treatment.getId(),
                        treatment.getTitle(),
                        treatment.getDescription(),
                        treatment.getStatus(),
                        treatment.getCurrentInstructions(),
                        treatment.getDiagnosis() != null
                                ? treatment.getDiagnosis().getId()
                                : null,
                        treatment.getDiagnosis() != null
                                ? treatment.getDiagnosis().getLabel()
                                : null,
                        treatment.getStartDate(),
                        treatment.getEndDate(),
                        treatment.getCreatedAt(),
                        treatment.getUpdatedAt()
                )
        );

    }


    public Page<AllergyResponse> getPatientAllergies(
            UUID patientId,
            AllergyClinicalStatus status,
            Pageable pageable
    ) {
        Page<Allergy> allergies = status == null
                ? allergyRepository.findByMedicalFolderPatientId(
                patientId, pageable
        )
                : allergyRepository.findByMedicalFolderPatientIdAndClinicalStatus(
                patientId, status, pageable
        );

        return allergies.map(allergy -> new AllergyResponse(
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

//    public Page<AllergyResponse>    getPatientAllergies(
//            UUID    patientId,
//            Pageable pageable
//    ) {
//
//        Page<Allergy>   allergies =
//                allergyRepository.findByMedicalFolderPatientId(
//                        patientId,
//                        pageable
//                );
//
//        return allergies.map(allergy ->
//                new AllergyResponse(
//                        allergy.getId(),
//                        allergy.getAllergen(),
//                        allergy.getAllergyType(),
//                        allergy.getReaction(),
//                        allergy.getSeverity(),
//                        allergy.getClinicalStatus(),
//                        allergy.getVerificationStatus(),
//                        allergy.getDiscoveredAt(),
//                        allergy.getNotes()
//                ));
//
//
//    }

    public Page<VaccinationResponse>    getPatientVaccinations(
            UUID        patientId,
            Pageable    pageable
    ) {

        Page<Vaccination>   vaccinations =
                vaccinationRepository.findByMedicalFolderPatientId(
                        patientId,
                        pageable
                );

        return  vaccinations.map(vaccination ->
                new VaccinationResponse(
                        vaccination.getId(),
                        vaccination.getVaccineName(),
                        vaccination.getDoseNumber(),
                        vaccination.getAdministrationDate(),
                        vaccination.getNextDueDate(),
                        vaccination.getStatus(),
                        vaccination.getNotes()
                ));

    }


    public Page<MedicalReportResponse>    getPatientMedicalReports(
            UUID        patientId,
            Pageable    pageable
    ) {

        Page<MedicalReport> medicalReports =
                medicalReportRepository.findByMedicalFolderPatientId(
                        patientId,
                        pageable
                );

        return medicalReports.map(medicalReport ->
                new MedicalReportResponse(
                        medicalReport.getId(),
                        medicalReport.getOriginalFileName(),
                        medicalReport.getContentType(),
                        medicalReport.getDocumentType(),
                        medicalReport.getTitle(),
                        medicalReport.getDescription(),
                        medicalReport.getFileId(),
                        medicalReport.getCreatedAt()
                ));

    }


    public  Page<PrescriptionResponse>  getPatientPrescriptions(
            UUID        patientId,
            Pageable    pageable
    )  {

        Page<Prescription>  prescriptions =
                prescriptionRepository.findByConsultationMedicalFolderPatientId(
                        patientId,
                        pageable
                );

        if (prescriptions.isEmpty()) {
            return Page.empty(pageable);
        }

        Set<UUID> doctorsIds = new HashSet<UUID>();
        for (Prescription prescription : prescriptions)
            doctorsIds.add(prescription.getDoctorId());

        List<DoctorSummaryResponse> doctorSummaryResponses =
                userServiceClient.getDoctorSummaries(
                        new DoctorSummaryBatchRequest(doctorsIds
                        ));

        Map<UUID, DoctorSummaryResponse> doctorsById =
                doctorSummaryResponses.stream()
                        .collect(Collectors.toMap(
                                DoctorSummaryResponse::getId,
                                doctor -> doctor
                        ));


        return prescriptions.map(prescription ->
                new PrescriptionResponse(
                        prescription.getId(),
                        prescription.getConsultation().getId(),
                        doctorsById.get(prescription.getDoctorId()),
                        prescription.getStatus(),
                        prescription.getGeneralInstructions(),
                        prescription.getValidUntil(),
                        prescription.getCreatedAt(),
                        prescription.getUpdatedAt()
                )
        );

    }



    public MedicalFolderOverviewResponse    getPatientMedicalFolderOverview(
            UUID    patientId
    ) {

        // get top3 active treatments
        List<Treatment> treatments =
                treatmentRepository.findTop3ByMedicalFolderPatientIdAndStatusOrderByStartDateDesc(
                        patientId,
                        TreatmentStatus.ACTIVE
                );

        List<TreatmentOverviewResponse> activeTreatments =
                treatments.stream()
                        .map(treatment ->
                                new TreatmentOverviewResponse(
                                        treatment.getId(),
                                        treatment.getTitle(),
                                        treatment.getStatus(),
                                        treatment.getStartDate(),
                                        treatment.getCurrentInstructions()
                                )
                        )
                        .toList();


        // get top3 active allergies
        List<Allergy> allergies =
                allergyRepository
                        .findTop3ByMedicalFolderPatientIdAndClinicalStatusOrderByDiscoveredAtDesc(
                                patientId,
                                AllergyClinicalStatus.ACTIVE
                        );

        List<AllergyOverviewResponse> activeAllergies =
                allergies.stream()
                        .map(allergy ->
                                new AllergyOverviewResponse(
                                        allergy.getId(),
                                        allergy.getAllergen(),
                                        allergy.getSeverity()
                                )
                        )
                        .toList();


        // next vaccination
        Optional<Vaccination> nextVaccinationOpt =
                vaccinationRepository
                        .findFirstByMedicalFolderPatientIdAndNextDueDateGreaterThanEqualOrderByNextDueDateAsc(
                                patientId,
                                LocalDate.now()
                        );

        VaccinationOverviewResponse nextVaccination =
                nextVaccinationOpt
                        .map(vaccination ->
                                new VaccinationOverviewResponse(
                                        vaccination.getId(),
                                        vaccination.getVaccineName(),
                                        vaccination.getNextDueDate()
                                )
                        )
                        .orElse(null);


        // latest consultation
        Optional<Consultation> latestConsultationOpt =
                consultationRepository
                        .findFirstByMedicalFolderPatientIdOrderByStartedAtDesc(
                                patientId
                        );

        ConsultationResponse latestConsultation = null;

        if (latestConsultationOpt.isPresent()) {

            Consultation consultation = latestConsultationOpt.get();


            DoctorPublicResponse doctorPublicResponse =
                    userServiceClient.getDoctorPublic(
                            consultation.getDoctorId()
                    );

            DoctorSummaryResponse doctor =
                    new DoctorSummaryResponse(
                            doctorPublicResponse.getUserId(),
                            doctorPublicResponse.getFirstName(),
                            doctorPublicResponse.getLastName(),
                            doctorPublicResponse.getSpecialtyName(),
                            doctorPublicResponse.getProfilePictureId()
                    );

            latestConsultation =
                    new ConsultationResponse(
                            consultation.getId(),
                            doctor,
                            consultation.getStatus(),
                            consultation.getMode(),
                            consultation.getChiefComplaint(),
                            consultation.getStartedAt(),
                            consultation.getClosedAt()
                    );

        }


        return new MedicalFolderOverviewResponse(
                treatmentRepository.countByMedicalFolderPatientIdAndStatus(
                        patientId,
                        TreatmentStatus.ACTIVE
                ),
                allergyRepository.countByMedicalFolderPatientIdAndClinicalStatus(
                        patientId,
                        AllergyClinicalStatus.ACTIVE
                ),
                activeTreatments,
                activeAllergies,
                nextVaccination,
                latestConsultation
        );

    }

}


















