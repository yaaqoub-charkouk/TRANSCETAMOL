package com.transcetamol.userservice.service;

import com.transcetamol.userservice.dto.CareDtos.*;
import com.transcetamol.userservice.models.*;
import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import com.transcetamol.userservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
public class AppointmentCareService {
    private final UserRepository users;
    private final PatientProfileRepository patients;
    private final DoctorProfileRepository doctors;
    private final DoctorPatientRepository relationships;
    private final AppointmentCareGrantRepository appointments;
    private final EstablishedConsultationRepository consultations;

    @Transactional
    public void update(UUID appointmentId, Appointment request) {
        lockPatient(request.doctorId(), request.patientId());
        var grant = appointments.findById(appointmentId).orElse(null);
        if (grant != null) {
            if (!grant.getDoctorId().equals(request.doctorId()) || !grant.getPatientId().equals(request.patientId())) {
                throw new ResponseStatusException(CONFLICT, "Appointment identity cannot change; revoke the old appointment first");
            }
            if (request.version() <= grant.getEventVersion()) return;
        } else {
            grant = new AppointmentCareGrant();
            grant.setAppointmentId(appointmentId);
            grant.setDoctorId(request.doctorId());
            grant.setPatientId(request.patientId());
        }
        grant.setEventVersion(request.version());
        grant.setGrantsAccess(request.grantsAccess());
        appointments.saveAndFlush(grant);
        var relationship = relationships.findByDoctorIdAndPatientId(request.doctorId(), request.patientId()).orElse(null);
        boolean booked = appointments.existsByDoctorIdAndPatientIdAndGrantsAccessTrue(request.doctorId(), request.patientId());
        if (relationship == null && !booked) return;
        if (relationship == null) {
            relationship = new DoctorPatient();
            relationship.setDoctorId(request.doctorId());
            relationship.setPatientId(request.patientId());
        }
        if (booked || relationship.isCareEstablished()) {
            if (relationship.getStatus() != DoctorPatientStatus.ACTIVE) relationship.setAssignedAt(LocalDateTime.now());
            relationship.setStatus(DoctorPatientStatus.ACTIVE);
            relationship.setEndedAt(null);
        } else if (relationship.getStatus() == DoctorPatientStatus.ACTIVE) {
            relationship.setStatus(DoctorPatientStatus.ENDED);
            relationship.setEndedAt(LocalDateTime.now());
        }
        relationships.save(relationship);
    }

    @Transactional
    public void establish(UUID consultationId, Consultation request) {
        lockPatient(request.doctorId(), request.patientId());
        var previous = consultations.findById(consultationId).orElse(null);
        if (previous != null) {
            if (!previous.getDoctorId().equals(request.doctorId()) || !previous.getPatientId().equals(request.patientId())) {
                throw new ResponseStatusException(CONFLICT, "Consultation ID already used");
            }
            return;
        }
        var relationship = relationships.findByDoctorIdAndPatientId(request.doctorId(), request.patientId())
                .filter(r -> r.getStatus() == DoctorPatientStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(CONFLICT, "Active care is required before a consultation"));
        relationship.setCareEstablished(true);
        relationships.save(relationship);
        var consultation = new EstablishedConsultation();
        consultation.setConsultationId(consultationId);
        consultation.setDoctorId(request.doctorId());
        consultation.setPatientId(request.patientId());
        consultations.save(consultation);
    }

    private void lockPatient(UUID doctorId, UUID patientId) {
        users.findForUpdate(patientId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Patient not found"));
        if (!patients.existsByUserId(patientId) || !doctors.existsByUserId(doctorId)) {
            throw new ResponseStatusException(NOT_FOUND, "Doctor or patient profile not found");
        }
    }
}
