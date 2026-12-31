package transcetamol.medical.services;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import transcetamol.medical.authorization.ConsultationAuthorizationService;
import transcetamol.medical.clients.UserServiceClient;
import transcetamol.medical.dto.consultation.*;
import transcetamol.medical.dto.diagnosis.DiagnosisResponse;
import transcetamol.medical.dto.external.user_service.DoctorPublicResponse;
import transcetamol.medical.dto.external.user_service.DoctorSummaryResponse;
import transcetamol.medical.dto.external.user_service.UserSummaryResponse;
import transcetamol.medical.dto.prescription.PrescriptionDetailsResponse;
import transcetamol.medical.dto.prescription.PrescriptionItemResponse;
import transcetamol.medical.enums.ConsultationMode;
import transcetamol.medical.dto.consultation.DoctorConsultationResponse.Patient;
import transcetamol.medical.enums.ConsultationStatus;
import transcetamol.medical.enums.PrescriptionStatus;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.exceptions.*;
import transcetamol.medical.models.*;
import transcetamol.medical.repositories.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import transcetamol.medical.dto.allergy.AllergyResponse;






@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final ConsultationAuthorizationService  consultationAuthorizationService;
    private final ConsultationRepository            consultationRepository;
    private final UserServiceClient                 userServiceClient;
    private final MedicalFolderRepository           medicalFolderRepository;
    private final ClinicalAssessmentRepository      clinicalAssessmentRepository;
    private final DiagnosisRepository               diagnosisRepository;
    private final PrescriptionRepository            prescriptionRepository;
    private final PrescriptionItemRepository        prescriptionItemRepository;
    private final DoctorNoteRepository              doctorNoteRepository;
    private final AllergyRepository                 allergyRepository;

    public Page<DoctorConsultationResponse> getDoctorConsultations(
            UUID doctorId,
            String search,
            ConsultationStatus status,
            ConsultationMode mode,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    ) {
        boolean searching = search != null && !search.isBlank();
        Map<UUID, Patient> matches = new HashMap<>();
        if (searching) {
            matches = getPatients(consultationRepository.findPatientIdsByDoctorId(doctorId));
            String name = search.trim().toLowerCase(Locale.ROOT);
            matches.values().removeIf(patient ->
                    !(patient.firstName() + " " + patient.lastName()).toLowerCase(Locale.ROOT).contains(name)
            );
            if (matches.isEmpty()) {
                return Page.empty(pageable);
            }
        }

        var consultations = consultationRepository.findDoctorConsultations(
                doctorId, status, mode, from, to, searching, List.copyOf(matches.keySet()), pageable
        );

        Map<UUID, Patient> patients = searching ? matches : getPatients(consultations.stream()
                .map(ConsultationRepository.DoctorVisit::getPatientId)
                .distinct()
                .toList());

        return consultations.map(c -> {
            UUID patientId = c.getPatientId();
            Patient patient = patients.computeIfAbsent(patientId, id -> new Patient(id, null, null, null));
            return new DoctorConsultationResponse(
                    c.getId(), patient, c.getStatus(), c.getMode(), c.getStartedAt(), c.getClosedAt()
            );
        });
    }

    private Map<UUID, Patient> getPatients(List<UUID> ids) {
        Map<UUID, Patient> patients = new HashMap<>();
        for (int start = 0; start < ids.size(); start += 100) {
            List<UUID> batch = ids.subList(start, Math.min(start + 100, ids.size()));
            for (UserSummaryResponse user : userServiceClient.getUsersBatch(batch)) {
                patients.put(user.getId(), new Patient(
                        user.getId(), user.getFirstName(), user.getLastName(), user.getProfilePictureId()
                ));
            }
        }
        return patients;
    }

    @Transactional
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
                        doctorPublicResponse.getUserId(),
                        doctorPublicResponse.getFirstName(),
                        doctorPublicResponse.getLastName(),
                        doctorPublicResponse.getSpecialtyName(),
                        doctorPublicResponse.getProfilePictureId()
                );

        // 2 - get patient info
        UserSummaryResponse patient =
                userServiceClient.getUserSummary(
                        consultation.getMedicalFolder().getPatientId()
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
                                        diagnosis.getCode(),
                                        diagnosis.isPrimary(),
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

        if (prescription != null && !consultationAuthorizationService.canReadPrescription(
                prescription,
                userId,
                role
        )) {
            prescription = null;
        }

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
                patient,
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

    @Transactional
    public StartConsultationResponse     startConsultation(
            StartConsultationRequest request,
            UUID    doctorId,
            Role    role,
            String  authorization
    )   {

        consultationAuthorizationService.authorizeStartConsultation(role); // CHANGE update it when appointement is done .

        MedicalFolder   medicalFolder =
                medicalFolderRepository.findByPatientId(request.getPatientId())
                        .orElseThrow(MedicalFolderNotFoundException::new);

        boolean hasOpenConsultation =
                consultationRepository.existsByMedicalFolder_IdAndStatus(
                        medicalFolder.getId(),
                        ConsultationStatus.OPEN
                );

        if (hasOpenConsultation) {
            throw new ConsultationAlreadyOpenException("Consultation already open");
        }


        // create the consultation :
        Consultation    consultation = new Consultation();

        consultation.setMedicalFolder(medicalFolder);
        consultation.setDoctorId(doctorId);
        consultation.setStatus(ConsultationStatus.OPEN);
        consultation.setMode(request.getMode());
        LocalDateTime now = LocalDateTime.now();

        consultation.setStartedAt(now);
        consultation.setCreatedAt(now);
        consultation.setUpdatedAt(now);

        Consultation savedConsultation =
                consultationRepository.save(consultation);

        // create a doctor-patient relationship .
        userServiceClient.assignPatientToDoctor(
                authorization,
                request.getPatientId()
        );

        return new StartConsultationResponse(
                savedConsultation.getId(),
                savedConsultation.getStatus(),
                savedConsultation.getMode(),
                savedConsultation.getStartedAt()
        );
    }

    @Transactional
    public UpdateChiefComplaintResponse updateChiefComplaint(
            UUID    consultationId,
            UpdateChiefComplaintRequest request,
            UUID    doctorId,
            Role    role
    ) {
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        consultation.setChiefComplaint(
                request.getChiefComplaint().trim()
        );

        consultation.setUpdatedAt(LocalDateTime.now());

        Consultation savedConsultation =
                consultationRepository.save(consultation);

        return new UpdateChiefComplaintResponse(
                savedConsultation.getId(),
                savedConsultation.getChiefComplaint(),
                savedConsultation.getUpdatedAt()
        );
    }


    @Transactional
    public ClinicalAssessmentResponse  updateClinicalAssessment(
            UUID    consultationId,
            ClinicalAssessmentRequest   request,
            UUID    doctorId,
            Role    role
    ) {

        Consultation    consultation = consultationRepository.findById(consultationId)
                .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        // get the clinical assessment and then modify it and save it :

        LocalDateTime now = LocalDateTime.now();

        ClinicalAssessment  assessment =
                clinicalAssessmentRepository.findByConsultation_Id(consultationId)
                        .orElseGet(() -> {
                            ClinicalAssessment      newAssessment = new ClinicalAssessment();

                            newAssessment.setConsultation(consultation);
                            newAssessment.setCreatedAt(now);

                            return  newAssessment;
                        }); // if not assessment found create one .

        assessment.setSubjectiveNotes(request.getSubjectiveNotes());
        assessment.setObjectiveFindings(request.getObjectiveFindings());
        assessment.setAssessmentSummary(request.getAssessmentSummary());
        assessment.setUpdatedAt(now);

        // save the updated assessment :
        ClinicalAssessment savedAssessment =
                clinicalAssessmentRepository.save(assessment);


        return new ClinicalAssessmentResponse(
                savedAssessment.getId(),
                savedAssessment.getSubjectiveNotes(),
                savedAssessment.getObjectiveFindings(),
                savedAssessment.getAssessmentSummary(),
                savedAssessment.getCreatedAt(),
                savedAssessment.getUpdatedAt()
        );
    }


    @Transactional
    public  CreateDiagnosisResponse  createDiagnosis(
            UUID    consultationId,
            CreateDiagnosisRequest  request,
            UUID    doctorId,
            Role    role
    ) {

        Consultation    consultation = consultationRepository.findById(consultationId)
                .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        // check : only one primary diagnosis
        if (Boolean.TRUE.equals(request.getPrimary())
                && diagnosisRepository
                .existsByConsultation_IdAndPrimaryTrue(consultationId)) {
            throw new PrimaryDiagnosisAlreadyExistsException();
        }

        LocalDateTime now = LocalDateTime.now();

        Diagnosis diagnosis = new Diagnosis();

        diagnosis.setConsultation(consultation);
        diagnosis.setCode(request.getCode());
        diagnosis.setLabel(request.getLabel().trim());
        diagnosis.setDescription(request.getDescription());
        diagnosis.setStatus(request.getStatus());
        diagnosis.setSeverity(request.getSeverity());
        diagnosis.setPrimary(request.getPrimary());
        diagnosis.setCreatedAt(now);

        Diagnosis savedDiagnosis =
                diagnosisRepository.save(diagnosis);

        return new CreateDiagnosisResponse(
                savedDiagnosis.getId(),
                savedDiagnosis.getCode(),
                savedDiagnosis.getLabel(),
                savedDiagnosis.getDescription(),
                savedDiagnosis.getStatus(),
                savedDiagnosis.getSeverity(),
                savedDiagnosis.isPrimary(),
                savedDiagnosis.getCreatedAt()
        );
        // CHANGES ,TODO: enforce at most one primary diagnosis per consultation.
    }

    @Transactional
    public void deleteDiagnosis(
            UUID consultationId,
            UUID diagnosisId,
            UUID doctorId,
            Role role
    ) {

        Consultation consultation =
                consultationRepository.findById(consultationId)
                        .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        Diagnosis diagnosis =
                diagnosisRepository
                        .findByIdAndConsultation_Id(
                                diagnosisId,
                                consultationId
                        )
                        .orElseThrow(DiagnosisNotFoundException::new);

        diagnosisRepository.delete(diagnosis);
    }


    @Transactional
    public CreateDiagnosisResponse updateDiagnosis(
            UUID consultationId,
            UUID diagnosisId,
            UpdateDiagnosisRequest request,
            UUID doctorId,
            Role role
    ) {

        Consultation consultation =
                consultationRepository.findById(consultationId)
                        .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        Diagnosis diagnosis =
                diagnosisRepository
                        .findByIdAndConsultation_Id(diagnosisId, consultationId)
                        .orElseThrow(DiagnosisNotFoundException::new);

        // check : only one primary diagnosis per consultation .
        if (Boolean.TRUE.equals(request.getPrimary())
                && diagnosisRepository
                .existsByConsultation_IdAndPrimaryTrueAndIdNot(
                        consultationId, diagnosisId
                )) {
            throw new PrimaryDiagnosisAlreadyExistsException();
        }
        // todo : add database migration
//        CREATE UNIQUE INDEX uq_diagnosis_primary_per_consultation
//        ON diagnosis (consultation_id)
//                WHERE is_primary = true;


        if (request.getCode() != null)
            diagnosis.setCode(request.getCode());

        if (request.getLabel() != null)
            diagnosis.setLabel(request.getLabel().trim());

        if (request.getDescription() != null)
            diagnosis.setDescription(request.getDescription());

        if (request.getStatus() != null)
            diagnosis.setStatus(request.getStatus());

        if (request.getSeverity() != null)
            diagnosis.setSeverity(request.getSeverity());

        if (request.getPrimary() != null)
            diagnosis.setPrimary(request.getPrimary());

        Diagnosis savedDiagnosis =
                diagnosisRepository.save(diagnosis);

        return new CreateDiagnosisResponse(
                savedDiagnosis.getId(),
                savedDiagnosis.getCode(),
                savedDiagnosis.getLabel(),
                savedDiagnosis.getDescription(),
                savedDiagnosis.getStatus(),
                savedDiagnosis.getSeverity(),
                savedDiagnosis.isPrimary(),
                savedDiagnosis.getCreatedAt()
        );
    }


    @Transactional
    public CreatePrescriptionResponse createPrescription(
            UUID consultationId,
            CreatePrescriptionRequest request,
            UUID doctorId,
            Role role
    ) {

        Consultation consultation =
                consultationRepository.findById(consultationId)
                        .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        boolean prescriptionExists =
                prescriptionRepository.existsByConsultation_Id(consultationId);

        if (prescriptionExists) {
            throw new PrescriptionAlreadyExistsException();
        }

        LocalDateTime now = LocalDateTime.now();

        Prescription prescription = new Prescription();

        prescription.setConsultation(consultation);
        prescription.setDoctorId(doctorId);
        prescription.setStatus(PrescriptionStatus.DRAFT);
        prescription.setGeneralInstructions(request.getGeneralInstructions());
        prescription.setValidUntil(request.getValidUntil());
        prescription.setCreatedAt(now);
        prescription.setUpdatedAt(now);

        Prescription savedPrescription =
                prescriptionRepository.save(prescription);

        return new CreatePrescriptionResponse(
                savedPrescription.getId(),
                savedPrescription.getStatus(),
                savedPrescription.getGeneralInstructions(),
                savedPrescription.getValidUntil(),
                savedPrescription.getCreatedAt()
        );
    }


    private Prescription getEditablePrescription(
            UUID consultationId,
            UUID doctorId,
            Role role
    ) {
        Consultation consultation =
                consultationRepository.findById(consultationId)
                        .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        Prescription prescription =
                prescriptionRepository.findByConsultation_Id(consultationId)
                        .orElseThrow(PrescriptionNotFoundException::new);

        if (prescription.getStatus() != PrescriptionStatus.DRAFT) {
            throw new PrescriptionNotEditableException();
        }

        return prescription;
    }

    @Transactional
    public CreatePrescriptionResponse updatePrescription(
            UUID consultationId,
            UpdatePrescriptionRequest request,
            UUID doctorId,
            Role role
    ) {
        Prescription prescription =
                getEditablePrescription(consultationId, doctorId, role);

        if (request.isInstructionsProvided()) {
            prescription.setGeneralInstructions(request.getGeneralInstructions());
        }
        if (request.isValidUntilProvided()) {
            prescription.setValidUntil(request.getValidUntil());
        }

        prescription.setUpdatedAt(LocalDateTime.now());

        return new CreatePrescriptionResponse(
                prescription.getId(),
                prescription.getStatus(),
                prescription.getGeneralInstructions(),
                prescription.getValidUntil(),
                prescription.getCreatedAt()
        );
    }

    @Transactional
    public void deletePrescription(
            UUID consultationId,
            UUID doctorId,
            Role role
    ) {
        Prescription prescription =
                getEditablePrescription(consultationId, doctorId, role);

        prescriptionItemRepository.deleteAll(prescription.getItems());
        prescriptionRepository.delete(prescription);
    }


    @Transactional
    public CreatePrescriptionItemResponse createPrescriptionItem(
            UUID consultationId,
            CreatePrescriptionItemRequest request,
            UUID doctorId,
            Role role
    ) {

        Consultation consultation =
                consultationRepository.findById(consultationId)
                        .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        Prescription prescription =
                prescriptionRepository.findByConsultation_Id(consultationId)
                        .orElseThrow(PrescriptionNotFoundException::new);

        if (prescription.getStatus() != PrescriptionStatus.DRAFT) {
            throw new PrescriptionNotEditableException();
        }

        LocalDateTime now = LocalDateTime.now();

        PrescriptionItem item = new PrescriptionItem();

        item.setPrescription(prescription);
        item.setType(request.getType());
        item.setLabel(request.getLabel().trim());
        item.setDetails(request.getDetails());
        item.setDosage(request.getDosage());
        item.setDosageUnit(request.getDosageUnit());
        item.setFrequency(request.getFrequency());
        item.setDuration(request.getDuration());
        item.setRoute(request.getRoute());
        item.setQuantity(request.getQuantity());
        item.setInstructions(request.getInstructions());
        item.setPriority(request.getPriority());
        item.setCreatedAt(now);

        PrescriptionItem savedItem =
                prescriptionItemRepository.save(item);

        prescription.setUpdatedAt(now); // dirty checking : jpa will save it automatically
//        prescriptionRepository.save(prescription);

        return new CreatePrescriptionItemResponse(
                savedItem.getId(),
                savedItem.getType(),
                savedItem.getLabel(),
                savedItem.getDetails(),
                savedItem.getDosage(),
                savedItem.getDosageUnit(),
                savedItem.getFrequency(),
                savedItem.getDuration(),
                savedItem.getRoute(),
                savedItem.getQuantity(),
                savedItem.getInstructions(),
                savedItem.getPriority(),
                savedItem.getCreatedAt()
        );
    }


    @Transactional
    public void deletePrescriptionItem(
            UUID consultationId,
            UUID itemId,
            UUID doctorId,
            Role role
    ) {

        Consultation consultation =
                consultationRepository.findById(consultationId)
                        .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        Prescription prescription =
                prescriptionRepository.findByConsultation_Id(consultationId)
                        .orElseThrow(PrescriptionNotFoundException::new);

        if (prescription.getStatus() != PrescriptionStatus.DRAFT) {
            throw new PrescriptionNotEditableException();
        }

        PrescriptionItem item =
                prescriptionItemRepository.findByIdAndPrescription_Id(
                        itemId,
                        prescription.getId()
                ).orElseThrow(PrescriptionItemNotFoundException::new);

        prescriptionItemRepository.delete(item);

        prescription.setUpdatedAt(LocalDateTime.now());
    }


    @Transactional
    public UpdatePrescriptionItemResponse updatePrescriptionItem(
            UUID consultationId,
            UUID itemId,
            UpdatePrescriptionItemRequest request,
            UUID doctorId,
            Role role
    ) {

        Consultation consultation =
                consultationRepository.findById(consultationId)
                        .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        Prescription prescription =
                prescriptionRepository.findByConsultation_Id(consultationId)
                        .orElseThrow(PrescriptionNotFoundException::new);

        if (prescription.getStatus() != PrescriptionStatus.DRAFT) {
            throw new PrescriptionNotEditableException();
        }

        PrescriptionItem item =
                prescriptionItemRepository.findByIdAndPrescription_Id(
                        itemId,
                        prescription.getId()
                ).orElseThrow(PrescriptionItemNotFoundException::new);

        if (request.getType() != null
                && request.getType() != item.getType()) {

            item.setType(request.getType());
            item.setDetails(null);
            item.setDosage(null);
            item.setDosageUnit(null);
            item.setFrequency(null);
            item.setDuration(null);
            item.setRoute(null);
            item.setQuantity(null);
            item.setInstructions(null);
            item.setPriority(null);
        }

        if (request.getLabel() != null)
            item.setLabel(request.getLabel().trim());

        if (request.getDetails() != null)
            item.setDetails(request.getDetails());

        if (request.getDosage() != null)
            item.setDosage(request.getDosage());

        if (request.getDosageUnit() != null)
            item.setDosageUnit(request.getDosageUnit());

        if (request.getFrequency() != null)
            item.setFrequency(request.getFrequency());

        if (request.getDuration() != null)
            item.setDuration(request.getDuration());

        if (request.getRoute() != null)
            item.setRoute(request.getRoute());

        if (request.getQuantity() != null)
            item.setQuantity(request.getQuantity());

        if (request.getInstructions() != null)
            item.setInstructions(request.getInstructions());

        if (request.getPriority() != null)
            item.setPriority(request.getPriority());

        PrescriptionItem savedItem =
                prescriptionItemRepository.save(item);

        prescription.setUpdatedAt(LocalDateTime.now());

        // TODO: add validation depending on PrescriptionItemType.

        return new UpdatePrescriptionItemResponse(
                savedItem.getId(),
                savedItem.getType(),
                savedItem.getLabel(),
                savedItem.getDetails(),
                savedItem.getDosage(),
                savedItem.getDosageUnit(),
                savedItem.getFrequency(),
                savedItem.getDuration(),
                savedItem.getRoute(),
                savedItem.getQuantity(),
                savedItem.getInstructions(),
                savedItem.getPriority(),
                savedItem.getCreatedAt()
        );
    }


    @Transactional
    public CreatePrescriptionResponse finalizePrescription(
            UUID consultationId,
            UUID doctorId,
            Role role
    ) {

        Consultation consultation =
                consultationRepository.findById(consultationId)
                        .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        Prescription prescription =
                prescriptionRepository.findByConsultation_Id(consultationId)
                        .orElseThrow(PrescriptionNotFoundException::new);

        if (prescription.getStatus() != PrescriptionStatus.DRAFT) {
            throw new PrescriptionNotFinalizableException();
        }

        if (!prescriptionItemRepository.existsByPrescription_Id(
                prescription.getId()
        )) {
            throw new PrescriptionEmptyException();
        }

        prescription.setStatus(PrescriptionStatus.FINAL);
        prescription.setUpdatedAt(LocalDateTime.now());

        Prescription savedPrescription =
                prescriptionRepository.save(prescription);

        return new CreatePrescriptionResponse(
                savedPrescription.getId(),
                savedPrescription.getStatus(),
                savedPrescription.getGeneralInstructions(),
                savedPrescription.getValidUntil(),
                savedPrescription.getCreatedAt()
        );
    }



    @Transactional
    public DoctorNoteResponse updateDoctorNote(
            UUID consultationId,
            DoctorNoteRequest request,
            UUID doctorId,
            Role role
    ) {

        Consultation consultation =
                consultationRepository.findById(consultationId)
                        .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        LocalDateTime now = LocalDateTime.now();

        DoctorNote note =
                doctorNoteRepository.findByConsultation_Id(consultationId)
                        .orElseGet(() -> {
                            DoctorNote newNote = new DoctorNote();

                            newNote.setConsultation(consultation);
                            newNote.setCreatedAt(now);

                            return newNote;
                        });

        note.setContent(request.getContent());
        note.setUpdatedAt(now);

        DoctorNote savedNote =
                doctorNoteRepository.save(note);

        return new DoctorNoteResponse(
                savedNote.getId(),
                savedNote.getContent(),
                savedNote.getCreatedAt(),
                savedNote.getUpdatedAt()
        );
    }


    @Transactional
    public AllergyResponse createAllergy(
            UUID consultationId,
            CreateAllergyRequest request,
            UUID doctorId,
            Role role
    ) {
        Consultation consultation =
                consultationRepository.findById(consultationId)
                        .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        LocalDateTime now = LocalDateTime.now();

        Allergy allergy = new Allergy();

        allergy.setMedicalFolder(consultation.getMedicalFolder());
        allergy.setSourceConsultation(consultation);
        allergy.setRecordedByDoctorId(doctorId);
        allergy.setAllergen(request.getAllergen().trim());
        allergy.setAllergyType(request.getAllergyType());
        allergy.setReaction(request.getReaction().trim());
        allergy.setSeverity(request.getSeverity());
        allergy.setClinicalStatus(request.getClinicalStatus());
        allergy.setVerificationStatus(request.getVerificationStatus());
        allergy.setDiscoveredAt(request.getDiscoveredAt());
        allergy.setNotes(request.getNotes());
        allergy.setCreatedAt(now);
        allergy.setUpdatedAt(now);

        Allergy savedAllergy = allergyRepository.save(allergy);

        return new AllergyResponse(
                savedAllergy.getId(),
                savedAllergy.getAllergen(),
                savedAllergy.getAllergyType(),
                savedAllergy.getReaction(),
                savedAllergy.getSeverity(),
                savedAllergy.getClinicalStatus(),
                savedAllergy.getVerificationStatus(),
                savedAllergy.getDiscoveredAt(),
                savedAllergy.getNotes()
        );
    }


    @Transactional
    public void closeConsultation(
            UUID consultationId,
            UUID doctorId,
            Role role
    ) {

        Consultation consultation =
                consultationRepository.findById(consultationId)
                        .orElseThrow(ConsultationNotFoundException::new);

        consultationAuthorizationService.authorizeModifyConsultation(
                consultation,
                doctorId,
                role
        );

        if (consultation.getChiefComplaint() == null ||
                consultation.getChiefComplaint().isBlank()) {
            throw new ConsultationIncompleteException(
                    "Chief complaint is required before closing consultation"
            );
        }

        boolean assessmentExists =
                clinicalAssessmentRepository
                        .existsByConsultation_Id(consultationId);

        if (!assessmentExists) {
            throw new ConsultationIncompleteException(
                    "Clinical assessment is required before closing consultation"
            );
        }

        boolean hasDraftPrescription =
                prescriptionRepository.existsByConsultation_IdAndStatus(
                        consultationId,
                        PrescriptionStatus.DRAFT
                );

        if (hasDraftPrescription) {
            throw new ConsultationHasDraftPrescriptionException();
        }

        LocalDateTime now = LocalDateTime.now();

        consultation.setStatus(ConsultationStatus.CLOSED);
        consultation.setClosedAt(now);
        consultation.setUpdatedAt(now);
    }

}
