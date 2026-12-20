package com.transcetamol.userservice.service;

import com.transcetamol.userservice.dto.PatientProfileResponse;
import com.transcetamol.userservice.dto.UpdatePatientProfileRequest;
import com.transcetamol.userservice.models.PatientProfile;
import com.transcetamol.userservice.exception.UserNotFoundException;
import com.transcetamol.userservice.repository.PatientProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import com.transcetamol.userservice.models.MedicalFolderProvisioning;
import com.transcetamol.userservice.repository.MedicalFolderProvisioningRepository;
import com.transcetamol.userservice.repository.UserRepository;

/** here controle profile patient */
@Service
public class PatientProfileService {

    private final PatientProfileRepository patientProfileRepository;

    private final MedicalFolderProvisioningRepository tasks;
    private final UserRepository users;

    public PatientProfileService(PatientProfileRepository patientProfileRepository,
                                 MedicalFolderProvisioningRepository tasks, UserRepository users) {
        this.tasks = tasks;
        this.users = users;
        this.patientProfileRepository = patientProfileRepository;
    }

    public PatientProfileResponse getPatientProfile(UUID patientId) {
        PatientProfile patientProfile = patientProfileRepository.findByUserId(patientId)
                .orElseThrow(() -> new UserNotFoundException("Patient profile not found for user id: " + patientId));
        return mapToPatientProfileResponse(patientProfile);
    }

    @Transactional
    public PatientProfileResponse updatePatientProfile(UUID userId, UpdatePatientProfileRequest request) {
        users.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));
        PatientProfile patientProfile = patientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Patient profile not found for user id: " + userId));

        if (request.getBloodType() != null) {
            patientProfile.setBloodType(request.getBloodType());
            MedicalFolderProvisioning task = tasks.findForUpdate(userId)
                    .orElseGet(() -> new MedicalFolderProvisioning(userId));
            task.queueBloodType(request.getBloodType());
            tasks.save(task);
        }
        if (request.getEmergencyContactName() != null) {
            patientProfile.setEmergencyContactName(request.getEmergencyContactName());
        }
        if (request.getEmergencyContactPhone() != null) {
            patientProfile.setEmergencyContactPhone(request.getEmergencyContactPhone());
        }
        if (request.getEmergencyContactRelationship() != null) {
            patientProfile.setEmergencyContactRelationship(request.getEmergencyContactRelationship());
        }

        return mapToPatientProfileResponse(patientProfileRepository.saveAndFlush(patientProfile));
    }

    public boolean patientExists(UUID patientId) {
        return patientProfileRepository.existsByUserId(patientId);
    }

    public PatientProfileResponse getInternalPatientProfile(UUID patientId) {
        PatientProfile patientProfile = patientProfileRepository.findByUserId(patientId)
                .orElseThrow(() -> new UserNotFoundException("Patient profile not found for user id: " + patientId));
        return mapToPatientProfileResponse(patientProfile);
    }

    private PatientProfileResponse mapToPatientProfileResponse(PatientProfile patientProfile) {
        return new PatientProfileResponse(
                patientProfile.getId(),
                patientProfile.getUserId(),
                patientProfile.getBloodType(),
                patientProfile.getEmergencyContactName(),
                patientProfile.getEmergencyContactPhone(),
                patientProfile.getEmergencyContactRelationship(),
                patientProfile.getCreatedAt(),
                patientProfile.getUpdatedAt()
        );
    }
}
