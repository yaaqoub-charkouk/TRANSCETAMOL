package com.transcetamol.userservice.service;

import com.transcetamol.userservice.dto.CompleteAdminProfileRequest;
import com.transcetamol.userservice.dto.CompleteDoctorProfileRequest;
import com.transcetamol.userservice.dto.CompletePatientProfileRequest;
import com.transcetamol.userservice.dto.CompleteResponsibleProfileRequest;
import com.transcetamol.userservice.dto.CompleteSecretaryProfileRequest;
import com.transcetamol.userservice.models.DoctorProfile;
import com.transcetamol.userservice.models.MedicalFolderProvisioning;
import com.transcetamol.userservice.models.PatientProfile;
import com.transcetamol.userservice.models.Specialty;
import com.transcetamol.userservice.models.User;
import com.transcetamol.userservice.exception.DuplicateResourceException;
import com.transcetamol.userservice.exception.UserNotFoundException;
import com.transcetamol.userservice.exception.UserValidationException;
import com.transcetamol.userservice.repository.AdminProfileRepository;
import com.transcetamol.userservice.repository.DoctorProfileRepository;
import com.transcetamol.userservice.repository.MedicalFolderProvisioningRepository;
import com.transcetamol.userservice.repository.PatientProfileRepository;
import com.transcetamol.userservice.repository.ResponsibleProfileRepository;
import com.transcetamol.userservice.repository.SecretaryProfileRepository;
import com.transcetamol.userservice.repository.SpecialtyRepository;
import com.transcetamol.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** complete profile with there roles and manage medical folder aussi */
@Service
public class ProfileCompletionService {

    private final UserRepository userRepository;
    private final MedicalFolderProvisioningRepository medicalFolderProvisioningRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final ResponsibleProfileRepository responsibleProfileRepository;
    private final SecretaryProfileRepository secretaryProfileRepository;
    private final AdminProfileRepository adminProfileRepository;
    private final SpecialtyRepository specialtyRepository;
    private final UserProfileRules userProfileRules;

    public ProfileCompletionService(UserRepository userRepository,
                                    MedicalFolderProvisioningRepository medicalFolderProvisioningRepository,
                                    DoctorProfileRepository doctorProfileRepository,
                                    PatientProfileRepository patientProfileRepository,
                                    ResponsibleProfileRepository responsibleProfileRepository,
                                    SecretaryProfileRepository secretaryProfileRepository,
                                    AdminProfileRepository adminProfileRepository,
                                    SpecialtyRepository specialtyRepository,
                                    UserProfileRules userProfileRules) {
        this.userRepository = userRepository;
        this.medicalFolderProvisioningRepository = medicalFolderProvisioningRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.responsibleProfileRepository = responsibleProfileRepository;
        this.secretaryProfileRepository = secretaryProfileRepository;
        this.adminProfileRepository = adminProfileRepository;
        this.specialtyRepository = specialtyRepository;
        this.userProfileRules = userProfileRules;
    }

    @Transactional
    public void completePatientProfile(UUID userId, CompletePatientProfileRequest request) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        PatientProfile patientProfile = patientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Patient profile not found for user id: " + userId));

        userProfileRules.fillUserProfileData(user, request.getPhoneNumber(), request.getGender(), request.getDateOfBirth(),
                request.getAddressLine(), request.getCity(), request.getPostalCode(), request.getCountry(),
                request.getPreferredLanguage(), request.getTimezone(), request.getProfilePictureId());

        if (request.getBloodType() != null) {
            patientProfile.setBloodType(request.getBloodType());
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

        userProfileRules.markProfileCompleted(user);
        userRepository.save(user);
        patientProfileRepository.save(patientProfile);
        if (patientProfile.getBloodType() != null) {
            MedicalFolderProvisioning task = medicalFolderProvisioningRepository.findForUpdate(userId)
                    .orElseGet(() -> new MedicalFolderProvisioning(userId));
            task.setBloodType(patientProfile.getBloodType());
            task.setCompletedAt(null);
            task.setAttempts(0);
            task.setNextAttemptAt(java.time.Instant.now());
            medicalFolderProvisioningRepository.save(task);
        }
    }

    @Transactional
    public void completeDoctorProfile(UUID userId, CompleteDoctorProfileRequest request) {
        if (request.getLicenseNumber() == null || request.getLicenseNumber().isBlank()) {
            throw new UserValidationException("License number is required for doctor profiles");
        }
        if (request.getConsultationMode() == null) {
            throw new UserValidationException("Consultation mode is required for doctor profiles");
        }

        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        DoctorProfile doctorProfile = doctorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Doctor profile not found for user id: " + userId));

        if (doctorProfileRepository.existsByLicenseNumberAndUserIdNot(request.getLicenseNumber(), userId)) {
            throw new DuplicateResourceException("License number already in use: " + request.getLicenseNumber());
        }
        if (request.getSpecialtyId() != null && !specialtyRepository.existsById(request.getSpecialtyId())) {
            throw new UserNotFoundException("Specialty not found with id: " + request.getSpecialtyId());
        }

        userProfileRules.fillUserProfileData(user, request.getPhoneNumber(), request.getGender(), request.getDateOfBirth(),
                request.getAddressLine(), request.getCity(), request.getPostalCode(), request.getCountry(),
                request.getPreferredLanguage(), request.getTimezone(), request.getProfilePictureId());

        doctorProfile.setLicenseNumber(request.getLicenseNumber());
        doctorProfile.setConsultationMode(request.getConsultationMode());
        if (request.getSpecialtyId() != null) {
            doctorProfile.setSpecialtyId(request.getSpecialtyId());
        }
        if (request.getYearsExperience() != null) {
            doctorProfile.setYearsExperience(request.getYearsExperience());
        }
        if (request.getBiography() != null) {
            doctorProfile.setBiography(request.getBiography());
        }
        if (request.getOfficeAddress() != null) {
            doctorProfile.setOfficeAddress(request.getOfficeAddress());
        }

        userProfileRules.markProfileCompleted(user);
        userRepository.save(user);
        doctorProfileRepository.save(doctorProfile);
    }

    @Transactional
    public void completeSecretaryProfile(UUID userId, CompleteSecretaryProfileRequest request) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        secretaryProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Secretary profile not found for user id: " + userId));

        userProfileRules.fillUserProfileData(user, request.getPhoneNumber(), request.getGender(), request.getDateOfBirth(),
                request.getAddressLine(), request.getCity(), request.getPostalCode(), request.getCountry(),
                request.getPreferredLanguage(), request.getTimezone(), request.getProfilePictureId());

        userProfileRules.markProfileCompleted(user);
        userRepository.save(user);
    }

    @Transactional
    public void completeResponsibleProfile(UUID userId, CompleteResponsibleProfileRequest request) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        responsibleProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Responsible profile not found for user id: " + userId));

        userProfileRules.fillUserProfileData(user, request.getPhoneNumber(), request.getGender(), request.getDateOfBirth(),
                request.getAddressLine(), request.getCity(), request.getPostalCode(), request.getCountry(),
                request.getPreferredLanguage(), request.getTimezone(), request.getProfilePictureId());

        userProfileRules.markProfileCompleted(user);
        userRepository.save(user);
    }

    @Transactional
    public void completeAdminProfile(UUID userId, CompleteAdminProfileRequest request) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        adminProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Admin profile not found for user id: " + userId));

        userProfileRules.fillUserProfileData(user, request.getPhoneNumber(), request.getGender(), request.getDateOfBirth(),
                request.getAddressLine(), request.getCity(), request.getPostalCode(), request.getCountry(),
                request.getPreferredLanguage(), request.getTimezone(), request.getProfilePictureId());

        userProfileRules.markProfileCompleted(user);
        userRepository.save(user);
    }
}
