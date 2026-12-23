package com.transcetamol.userservice.service;

import com.transcetamol.userservice.dto.DoctorPatientResponse;
import com.transcetamol.userservice.dto.DoctorPatientsPageResponse;
import com.transcetamol.userservice.dto.PatientDoctorResponse;
import com.transcetamol.userservice.exception.UserNotFoundException;
import com.transcetamol.userservice.models.DoctorPatient;
import com.transcetamol.userservice.models.User;
import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import com.transcetamol.userservice.models.enums.FriendshipStatus;
import com.transcetamol.userservice.repository.DoctorPatientRepository;
import com.transcetamol.userservice.repository.DoctorProfileRepository;
import com.transcetamol.userservice.repository.PatientProfileRepository;
import com.transcetamol.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** nanages clinical doctor–patient relationships independently de friendships */
@Service
public class DoctorPatientService {
    private final com.transcetamol.userservice.repository.AppointmentCareGrantRepository careGrants;
    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final DoctorPatientRepository doctorPatientRepository;
    private final DoctorProfileService doctorProfileService;

    public DoctorPatientService(com.transcetamol.userservice.repository.AppointmentCareGrantRepository careGrants,
                                UserRepository userRepository,
                                DoctorProfileRepository doctorProfileRepository,
                                PatientProfileRepository patientProfileRepository,
                                DoctorPatientRepository doctorPatientRepository,
                                DoctorProfileService doctorProfileService) {
        this.careGrants = careGrants;
        this.userRepository = userRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.doctorPatientRepository = doctorPatientRepository;
        this.doctorProfileService = doctorProfileService;
    }

    @Transactional
    public void assignPatientToDoctor(UUID doctorId, UUID patientId, Boolean primaryDoctor) {
        userRepository.findForUpdate(patientId).orElseThrow(() -> new UserNotFoundException("Patient not found"));
        if (!doctorProfileRepository.existsByUserId(doctorId)) {
            throw new UserNotFoundException("Doctor profile not found for user id: " + doctorId);
        }
        if (!patientProfileRepository.existsByUserId(patientId)) {
            throw new UserNotFoundException("Patient profile not found for user id: " + patientId);
        }

        DoctorPatient existing = doctorPatientRepository.findByDoctorIdAndPatientId(doctorId, patientId).orElse(null);
        if (existing != null && existing.getStatus() != null) return;
        DoctorPatient relationship = existing == null ? new DoctorPatient() : existing;
        relationship.setDoctorId(doctorId);
        relationship.setPatientId(patientId);
        relationship.setPrimaryDoctor(Boolean.TRUE.equals(primaryDoctor));
        relationship.setStatus(DoctorPatientStatus.ACTIVE);
        relationship.setAssignedAt(LocalDateTime.now());
        relationship.setEndedAt(null);
        doctorPatientRepository.save(relationship);
    }

    @Transactional
    public void removePatientFromDoctor(UUID doctorId, UUID patientId) {
        userRepository.findForUpdate(patientId).orElseThrow(() -> new UserNotFoundException("Patient not found"));
        DoctorPatient doctorPatient = doctorPatientRepository.findByDoctorIdAndPatientId(doctorId, patientId)
                .orElseThrow(() -> new UserNotFoundException(
                        "Assignment not found for doctor " + doctorId + " and patient " + patientId));

        if (doctorPatient.getStatus() == null) throw new UserNotFoundException("Clinical assignment not found");
        if (doctorPatient.isCareEstablished()
                || careGrants.existsByDoctorIdAndPatientIdAndGrantsAccessTrue(doctorId, patientId)) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                    "Care cannot end while an appointment grants access or a consultation has established care");
        }
        doctorPatient.setStatus(DoctorPatientStatus.ENDED);
        doctorPatient.setEndedAt(LocalDateTime.now());
        doctorPatientRepository.save(doctorPatient);
    }

    @Transactional(readOnly = true)
    public DoctorPatientsPageResponse getDoctorPatients(UUID doctorId, String search,
            DoctorPatientStatus status, Boolean primaryDoctor, int page, int size) {
        if (page < 0 || size < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be at least 0 and size at least 1");
        }
        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(java.util.Locale.ROOT);
        Page<DoctorPatient> assignments = doctorPatientRepository.findDoctorPatients(
                doctorId, normalizedSearch, status != null,
                status == null ? DoctorPatientStatus.ACTIVE : status,
                primaryDoctor != null, primaryDoctor == null ? false : primaryDoctor,
                PageRequest.of(page, size));
        List<UUID> patientIds = assignments.getContent().stream()
                .map(DoctorPatient::getPatientId)
                .collect(Collectors.toList());
        Map<UUID, User> patientMap = userRepository.findAllById(patientIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        List<DoctorPatientResponse> content = assignments.getContent().stream()
                .map(dp -> {
                    User patient = patientMap.get(dp.getPatientId());
                    String firstname = patient != null ? patient.getFirstName() : null;
                    String lastname = patient != null ? patient.getLastName() : null;
                    return new DoctorPatientResponse(
                            dp.getDoctorId(), dp.getPatientId(),
                            firstname, lastname,
                            patient != null ? patient.getProfilePictureId() : null,
                            patient != null && patient.getDateOfBirth() != null
                                    ? Period.between(patient.getDateOfBirth(), LocalDate.now()).getYears() : null,
                            patient != null ? patient.getGender() : null,
                            dp.getPrimaryDoctor(), dp.getStatus(), dp.getAssignedAt());
                })
                .collect(Collectors.toList());
        return new DoctorPatientsPageResponse(content, assignments.getNumber(), assignments.getSize(),
                assignments.getTotalElements(), assignments.getTotalPages());
    }

    @Transactional(readOnly = true)
    public List<PatientDoctorResponse> getPatientDoctors(UUID patientId, DoctorPatientStatus status) {
        List<DoctorPatient> assignments = status == null
                ? doctorPatientRepository.findByPatientIdAndStatusIsNotNull(patientId)
                : doctorPatientRepository.findByPatientIdAndStatus(patientId, status);

        return assignments.stream()
                .map(assignment -> new PatientDoctorResponse(
                        doctorProfileService.getDoctorPublicProfile(assignment.getDoctorId()),
                        assignment.getPrimaryDoctor(),
                        assignment.getStatus(),
                        assignment.getAssignedAt()
                ))
                .collect(Collectors.toList());
    }

    public boolean isDoctorPatientRelationshipActive(UUID doctorId, UUID patientId) {
        return doctorPatientRepository.existsByDoctorIdAndPatientIdAndStatus(
                doctorId, patientId, DoctorPatientStatus.ACTIVE);
    }

    public boolean canChat(UUID doctorId, UUID patientId) {
        return doctorPatientRepository.findByDoctorIdAndPatientId(doctorId, patientId)
                .map(relationship -> relationship.getStatus() == DoctorPatientStatus.ACTIVE
                        || relationship.getFriendshipStatus() == FriendshipStatus.ACCEPTED)
                .orElse(false);
    }
}
