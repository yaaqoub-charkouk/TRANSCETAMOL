package transcetamol.medical.authorization;


import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import transcetamol.medical.clients.UserServiceClient;
import transcetamol.medical.enums.ConsultationStatus;
import transcetamol.medical.enums.PrescriptionStatus;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.exceptions.ConsultationClosedException;
import transcetamol.medical.models.Consultation;
import transcetamol.medical.models.Prescription;

import java.util.UUID;


@Service
@RequiredArgsConstructor
public class ConsultationAuthorizationService {

    private final UserServiceClient userServiceClient;


    // doctor access to general patient medical data:
    public void authorizeDoctorPatientDataAccess(
            UUID doctorId,
            UUID patientId,
            Role role
    ) {
        if (doctorId == null || patientId == null || role != Role.DOCTOR) {
            throw new AccessDeniedException("Access denied");
        }

        boolean hasActiveRelationship =
                userServiceClient.hasActiveDoctorPatientRelationship(
                        doctorId,
                        patientId
                );

        if (!hasActiveRelationship) {
            throw new AccessDeniedException(
                    "You are not authorized to access this patient's medical data"
            );
        }
    }


    public void authorizeParentRead(
            UUID parentId,
            UUID childId
    ) {
        Boolean approved;
        try {
            approved = userServiceClient.isApprovedParent(
                    parentId,
                    childId
            );
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Family access check is unavailable",
                    exception
            );
        }
        if (approved == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Family access check is unavailable"
            );
        }
        if (!approved) {
            throw new AccessDeniedException(
                    "Access denied"
            );
        }
    }

    // authorization
    public void authorizeRead(
            Consultation consultation,
            UUID userId,
            Role role
    ) {
        if (consultation.getStatus() == ConsultationStatus.OPEN
                && (role != Role.DOCTOR || !userId.equals(consultation.getDoctorId()))) {
            throw new AccessDeniedException("Access denied");
        }

        switch (role) {

            case PATIENT -> authorizePatient(
                    consultation,
                    userId
            );

            case DOCTOR -> authorizeDoctor(
                    consultation,
                    userId
            );

            default ->
                    throw new AccessDeniedException("Access denied");
        }
    }

    // Called after checking access to the consultation or medical folder.
    public boolean canReadPrescription(
            Prescription prescription,
            UUID userId,
            Role role
    ) {
        Consultation consultation = prescription.getConsultation();

        if (consultation.getStatus() == ConsultationStatus.OPEN
                || prescription.getStatus() == PrescriptionStatus.DRAFT) {
            return role == Role.DOCTOR && userId.equals(consultation.getDoctorId());
        }

        return true;
    }

    // the patient must own the consultation
    private void authorizePatient(
            Consultation consultation,
            UUID userId
    ) {
        UUID patientId =
                consultation.getMedicalFolder().getPatientId();

        if (!patientId.equals(userId)) {
            throw new AccessDeniedException("Access denied");
        }
    }

    // 2 cases : the consultation is patient's or doctor's & the patient is currently the doctor's
    private void authorizeDoctor(
            Consultation consultation,
            UUID doctorId
    ) {
        // if the consultation is the doctor's
        if (consultation.getDoctorId().equals(doctorId)) {
            return;
        }

        UUID patientId =
                consultation.getMedicalFolder().getPatientId();
        // if the patient has an active relationship with the doctor .
        boolean hasActiveRelationship =
                userServiceClient.hasActiveDoctorPatientRelationship(
                        doctorId,
                        patientId
                );

        if (!hasActiveRelationship) {
            throw new AccessDeniedException("Access denied");
        }
    }



    public void authorizeStartConsultation(Role role) {
        if (role != Role.DOCTOR)
        {
            throw new AccessDeniedException("Only verified doctors can start consultations");
        }
    }

    public void authorizeModifyConsultation(
            Consultation consultation,
            UUID doctorId,
            Role role
    ) {
        if (role != Role.DOCTOR) {
            throw new AccessDeniedException(
                    "Only doctors can modify consultations"
            );
        }

        if (!consultation.getDoctorId().equals(doctorId)) {
            throw new AccessDeniedException(
                    "You cannot modify this consultation"
            );
        }

        if (consultation.getStatus() == ConsultationStatus.CLOSED) {
            throw new ConsultationClosedException();
        }
    }
}
