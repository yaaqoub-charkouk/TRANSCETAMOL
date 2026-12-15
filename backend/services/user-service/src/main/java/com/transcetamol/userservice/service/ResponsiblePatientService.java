package com.transcetamol.userservice.service;

import com.transcetamol.userservice.dto.ResponsiblePatientResponse;
import com.transcetamol.userservice.models.ResponsiblePatient;
import com.transcetamol.userservice.models.User;
import com.transcetamol.userservice.models.enums.ResponsibleRelationship;
import com.transcetamol.userservice.exception.DuplicateResourceException;
import com.transcetamol.userservice.exception.UserNotFoundException;
import com.transcetamol.userservice.repository.PatientProfileRepository;
import com.transcetamol.userservice.repository.ResponsiblePatientRepository;
import com.transcetamol.userservice.repository.ResponsibleProfileRepository;
import com.transcetamol.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** assignement between Responsible and Patinet */
@Service
public class ResponsiblePatientService {

    private final UserRepository userRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final ResponsibleProfileRepository responsibleProfileRepository;
    private final ResponsiblePatientRepository responsiblePatientRepository;

    public ResponsiblePatientService(UserRepository userRepository,
                                     PatientProfileRepository patientProfileRepository,
                                     ResponsibleProfileRepository responsibleProfileRepository,
                                     ResponsiblePatientRepository responsiblePatientRepository) {
        this.userRepository = userRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.responsibleProfileRepository = responsibleProfileRepository;
        this.responsiblePatientRepository = responsiblePatientRepository;
    }

    @Transactional
    public void assignResponsibleToPatient(UUID responsibleId, UUID patientId,
                                           ResponsibleRelationship relationship) {
        if (!patientProfileRepository.existsByUserId(responsibleId)
                && !responsibleProfileRepository.existsByUserId(responsibleId)) {
            throw new UserNotFoundException("Responsible profile not found for user id: " + responsibleId);
        }
        if (!patientProfileRepository.existsByUserId(patientId)) {
            throw new UserNotFoundException("Patient profile not found for user id: " + patientId);
        }

        ResponsiblePatient existing = responsiblePatientRepository
                .findByResponsibleIdAndPatientId(responsibleId, patientId).orElse(null);
        if (existing != null) {
            throw new DuplicateResourceException(
                    "Patient " + patientId + " is already assigned to responsible " + responsibleId);
        }

        ResponsiblePatient responsiblePatient = new ResponsiblePatient(responsibleId, patientId, relationship);
        responsiblePatientRepository.save(responsiblePatient);
    }

    @Transactional
    public void removeResponsibleFromPatient(UUID responsibleId, UUID patientId) {
        ResponsiblePatient responsiblePatient = responsiblePatientRepository
                .findByResponsibleIdAndPatientId(responsibleId, patientId)
                .orElseThrow(() -> new UserNotFoundException(
                        "Assignment not found for responsible " + responsibleId + " and patient " + patientId));
        responsiblePatientRepository.delete(responsiblePatient);
    }

    public List<ResponsiblePatientResponse> getResponsiblePatients(UUID responsibleId) {
        List<ResponsiblePatient> assignments = responsiblePatientRepository.findByResponsibleId(responsibleId);
        List<UUID> patientIds = assignments.stream()
                .map(ResponsiblePatient::getPatientId)
                .collect(Collectors.toList());
        Map<UUID, User> patientMap = userRepository.findAllById(patientIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return assignments.stream()
                .map(rp -> {
                    User patient = patientMap.get(rp.getPatientId());
                    String firstname = patient != null ? patient.getFirstName() : null;
                    String lastname = patient != null ? patient.getLastName() : null;
                    return new ResponsiblePatientResponse(
                            rp.getResponsibleId(), rp.getPatientId(),
                            firstname, lastname,
                            rp.getRelationship(), rp.getAssignedAt());
                })
                .collect(Collectors.toList());
    }

    public List<ResponsiblePatientResponse> getPatientResponsibles(UUID patientId) {
        List<ResponsiblePatient> assignments = responsiblePatientRepository.findByPatientId(patientId);
        List<UUID> responsibleIds = assignments.stream()
                .map(ResponsiblePatient::getResponsibleId)
                .collect(Collectors.toList());
        Map<UUID, User> responsibleMap = userRepository.findAllById(responsibleIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return assignments.stream()
                .map(rp -> {
                    User responsible = responsibleMap.get(rp.getResponsibleId());
                    String firstname = responsible != null ? responsible.getFirstName() : null;
                    String lastname = responsible != null ? responsible.getLastName() : null;
                    return new ResponsiblePatientResponse(
                            rp.getResponsibleId(), rp.getPatientId(),
                            firstname, lastname,
                            rp.getRelationship(), rp.getAssignedAt());
                })
                .collect(Collectors.toList());
    }
}
