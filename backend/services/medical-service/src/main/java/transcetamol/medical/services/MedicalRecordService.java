package transcetamol.medical.services;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import transcetamol.medical.authorization.ConsultationAuthorizationService;
import transcetamol.medical.dto.allergy.AllergyResponse;
import transcetamol.medical.dto.prescription.PrescriptionDetailsResponse;
import transcetamol.medical.dto.treatment.TreatmentResponse;
import transcetamol.medical.dto.vaccination.VaccinationResponse;
import transcetamol.medical.dto.medicalReport.MedicalReportResponse;
import transcetamol.medical.dto.prescription.PrescriptionItemResponse;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.models.MedicalFolder;
import transcetamol.medical.repositories.*;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MedicalRecordService {

    private final AllergyRepository                  allergyRepository;
    private final PrescriptionRepository             prescriptionRepository;
    private final TreatmentRepository                treatmentRepository;
    private final VaccinationRepository              vaccinationRepository;
    private final MedicalReportRepository            medicalReportRepository;
    private final ConsultationAuthorizationService   authorization;

    public AllergyResponse getAllergy(
            UUID id,
            UUID userId,
            Role role
    ) {
        requireReader(
                userId,
                role
        );

        var record =
                allergyRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Allergy not found"
                        ));

        authorize(
                record.getMedicalFolder(),
                userId,
                role
        );

        return new AllergyResponse(
                record.getId(),
                record.getAllergen(),
                record.getAllergyType(),
                record.getReaction(),
                record.getSeverity(),
                record.getClinicalStatus(),
                record.getVerificationStatus(),
                record.getDiscoveredAt(),
                record.getNotes()
        );
    }


    public PrescriptionDetailsResponse getPrescription(
            UUID id,
            UUID userId,
            Role role
    ) {
        requireReader(
                userId,
                role
        );

        var record =
                prescriptionRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Prescription not found"
                        ));

        authorize(
                record.getConsultation().getMedicalFolder(),
                userId,
                role
        );

        if (!authorization.canReadPrescription(record, userId, role)) {
            throw new AccessDeniedException("Access denied");
        }

        var items = record.getItems()
                .stream()
                .map(item -> new PrescriptionItemResponse(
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
                ))
                .toList();

        return new PrescriptionDetailsResponse(
                record.getId(),
                record.getStatus(),
                record.getGeneralInstructions(),
                record.getValidUntil(),
                items,
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }


    public TreatmentResponse getTreatment(
            UUID id,
            UUID userId,
            Role role
    ) {
        requireReader(
                userId,
                role
        );

        var record =
                treatmentRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Treatment not found"
                        ));

        authorize(
                record.getMedicalFolder(),
                userId,
                role
        );

        return new TreatmentResponse(
                record.getId(),
                record.getTitle(),
                record.getDescription(),
                record.getStatus(),
                record.getCurrentInstructions(),
                record.getDiagnosis() == null
                        ? null
                        : record.getDiagnosis().getId(),
                record.getDiagnosis() == null
                        ? null
                        : record.getDiagnosis().getLabel(),
                record.getStartDate(),
                record.getEndDate(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }


    public VaccinationResponse getVaccination(
            UUID id,
            UUID userId,
            Role role
    ) {
        requireReader(
                userId,
                role
        );

        var record =
                vaccinationRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Vaccination not found"
                        ));

        authorize(
                record.getMedicalFolder(),
                userId,
                role
        );

        return new VaccinationResponse(
                record.getId(),
                record.getVaccineName(),
                record.getDoseNumber(),
                record.getAdministrationDate(),
                record.getNextDueDate(),
                record.getStatus(),
                record.getNotes()
        );
    }


    public MedicalReportResponse getMedicalReport(
            UUID id,
            UUID userId,
            Role role
    ) {
        requireReader(
                userId,
                role
        );

        var record =
                medicalReportRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Medical report not found"
                        ));

        authorize(
                record.getMedicalFolder(),
                userId,
                role
        );

        return new MedicalReportResponse(
                record.getId(),
                record.getOriginalFileName(),
                record.getContentType(),
                record.getDocumentType(),
                record.getTitle(),
                record.getDescription(),
                record.getFileId(),
                record.getCreatedAt()
        );
    }





    private void requireReader(
            UUID userId,
            Role role
    ) {
        if (userId == null || (role != Role.PATIENT && role != Role.DOCTOR)) {
            throw new AccessDeniedException("Only patients and doctors can read medical records");
        }
    }


    private void authorize(
            MedicalFolder folder,
            UUID userId,
            Role role
    ) {
        UUID patientId = folder.getPatientId();

        if (role == Role.PATIENT) {
            if (!userId.equals(patientId)) {
                throw new AccessDeniedException("Access denied");
            }
        } else {
            // Match doctor AI/folder access: an active relationship is required,
            // even if the caller originally authored this record.
            authorization.authorizeDoctorPatientDataAccess(
                    userId,
                    patientId,
                    role
            );
        }
    }
}
