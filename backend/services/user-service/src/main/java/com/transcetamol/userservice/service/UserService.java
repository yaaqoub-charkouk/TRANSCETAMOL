package com.transcetamol.userservice.service;

import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.models.*;
import com.transcetamol.userservice.models.enums.ConsultationMode;
import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import com.transcetamol.userservice.models.enums.DoctorSecretaryStatus;
import com.transcetamol.userservice.models.enums.Gender;
import com.transcetamol.userservice.models.enums.PreferredLanguage;
import com.transcetamol.userservice.models.enums.RegistrationStatus;
import com.transcetamol.userservice.models.enums.ResponsibleRelationship;
import com.transcetamol.userservice.models.enums.Role;
import com.transcetamol.userservice.exception.DuplicateResourceException;
import com.transcetamol.userservice.exception.UserNotFoundException;
import com.transcetamol.userservice.exception.UserValidationException;
import com.transcetamol.userservice.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    @org.springframework.beans.factory.annotation.Value("${phone-verification.enabled:false}")
    private boolean phoneVerificationEnabled;

    private final UserRepository userRepository;
    private final MedicalFolderProvisioningRepository medicalFolderProvisioningRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final ResponsibleProfileRepository responsibleProfileRepository;
    private final SecretaryProfileRepository secretaryProfileRepository;
    private final AdminProfileRepository adminProfileRepository;
    private final SpecialtyRepository specialtyRepository;
    private final DoctorPatientRepository doctorPatientRepository;
    private final ResponsiblePatientRepository responsiblePatientRepository;
    private final DoctorSecretaryRepository doctorSecretaryRepository;

    public UserService(UserRepository userRepository,
                       MedicalFolderProvisioningRepository medicalFolderProvisioningRepository,
                       DoctorProfileRepository doctorProfileRepository,
                       PatientProfileRepository patientProfileRepository,
                       ResponsibleProfileRepository responsibleProfileRepository,
                       SecretaryProfileRepository secretaryProfileRepository,
                       AdminProfileRepository adminProfileRepository,
                       SpecialtyRepository specialtyRepository,
                       DoctorPatientRepository doctorPatientRepository,
                       ResponsiblePatientRepository responsiblePatientRepository,
                       DoctorSecretaryRepository doctorSecretaryRepository) {
        this.userRepository = userRepository;
        this.medicalFolderProvisioningRepository = medicalFolderProvisioningRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.responsibleProfileRepository = responsibleProfileRepository;
        this.secretaryProfileRepository = secretaryProfileRepository;
        this.adminProfileRepository = adminProfileRepository;
        this.specialtyRepository = specialtyRepository;
        this.doctorPatientRepository = doctorPatientRepository;
        this.responsiblePatientRepository = responsiblePatientRepository;
        this.doctorSecretaryRepository = doctorSecretaryRepository;
    }

    // ==================== USER PROFILE MANAGEMENT ====================

    @Transactional
    public UUID createUserProfile(CreateUserProfileRequest request) {
        validateCreateUserRequest(request);

        if (userRepository.existsById(request.getUserId())) {
            throw new DuplicateResourceException("User already exists with id: " + request.getUserId());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already in use: " + request.getEmail());
        }

        User user = new User();
        user.setId(request.getUserId());
        user.setFirstName(trimToNull(request.getFirstName()));
        user.setLastName(trimToNull(request.getLastName()));
        user.setEmail(request.getEmail());
        user.setRegistrationStatus(RegistrationStatus.PENDING);
        user.setEmailVerified(false);
        user.setPhoneVerified(false);
        user.setProfileCompleted(false);

        userRepository.save(user);

        switch (request.getRole()) {
            case DOCTOR:
                doctorProfileRepository.save(new DoctorProfile(user.getId()));
                break;

            case PATIENT:
                patientProfileRepository.save(new PatientProfile(user.getId()));
                break;

            case RESPONSIBLE:
                responsibleProfileRepository.save(new ResponsibleProfile(user.getId()));
                break;

            case SECRETARY:
                secretaryProfileRepository.save(new SecretaryProfile(user.getId()));
                break;

            case ADMIN:
                adminProfileRepository.save(new AdminProfile(user.getId()));
                break;
        }

        medicalFolderProvisioningRepository.save(new MedicalFolderProvisioning(user.getId()));
        return user.getId();
    }

    private void validateCreateUserRequest(CreateUserProfileRequest request) {
        if (request.getUserId() == null) {
            throw new UserValidationException("User ID is required");
        }
        if (request.getRole() == null) {
            throw new UserValidationException("Role is required");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new UserValidationException("Email is required");
        }
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    // ==================== REGISTRATION STATUS ====================

    @Transactional
    public void setEmailVerified(UUID userId, boolean verified) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        user.setEmailVerified(verified);
        updateRegistrationStatus(user);
        userRepository.save(user);
    }

    @Transactional
    public void setPhoneVerified(UUID userId, boolean verified) {
        if (verified) throw new UserValidationException("Use the SMS verification check endpoint to verify a phone.");
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        user.setPhoneVerified(verified);
        updateRegistrationStatus(user);
        userRepository.save(user);
    }

    private void updateRegistrationStatus(User user) {
        if (user.getRegistrationStatus() == RegistrationStatus.SUSPENDED) {
            return;
        }
        if (user.isProfileCompleted() && user.isEmailVerified() && (!phoneVerificationEnabled || user.isPhoneVerified())) {
            user.setRegistrationStatus(RegistrationStatus.ACTIVE);
        } else {
            user.setRegistrationStatus(RegistrationStatus.PENDING);
        }
    }

    // ==================== PROFILE COMPLETION ====================

    @Transactional
    public void completePatientProfile(UUID userId, CompletePatientProfileRequest request) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        PatientProfile patientProfile = patientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Patient profile not found for user id: " + userId));

        fillUserProfileData(user, request.getPhoneNumber(), request.getGender(), request.getDateOfBirth(),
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

        markProfileCompleted(user);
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

        fillUserProfileData(user, request.getPhoneNumber(), request.getGender(), request.getDateOfBirth(),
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

        markProfileCompleted(user);
        userRepository.save(user);
        doctorProfileRepository.save(doctorProfile);
    }

    @Transactional
    public void completeSecretaryProfile(UUID userId, CompleteSecretaryProfileRequest request) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        secretaryProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Secretary profile not found for user id: " + userId));

        fillUserProfileData(user, request.getPhoneNumber(), request.getGender(), request.getDateOfBirth(),
                request.getAddressLine(), request.getCity(), request.getPostalCode(), request.getCountry(),
                request.getPreferredLanguage(), request.getTimezone(), request.getProfilePictureId());

        markProfileCompleted(user);
        userRepository.save(user);
    }

    @Transactional
    public void completeResponsibleProfile(UUID userId, CompleteResponsibleProfileRequest request) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        responsibleProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Responsible profile not found for user id: " + userId));

        fillUserProfileData(user, request.getPhoneNumber(), request.getGender(), request.getDateOfBirth(),
                request.getAddressLine(), request.getCity(), request.getPostalCode(), request.getCountry(),
                request.getPreferredLanguage(), request.getTimezone(), request.getProfilePictureId());

        markProfileCompleted(user);
        userRepository.save(user);
    }

    @Transactional
    public void completeAdminProfile(UUID userId, CompleteAdminProfileRequest request) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        adminProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Admin profile not found for user id: " + userId));

        fillUserProfileData(user, request.getPhoneNumber(), request.getGender(), request.getDateOfBirth(),
                request.getAddressLine(), request.getCity(), request.getPostalCode(), request.getCountry(),
                request.getPreferredLanguage(), request.getTimezone(), request.getProfilePictureId());

        markProfileCompleted(user);
        userRepository.save(user);
    }

    private void fillUserProfileData(User user, String phoneNumber, Gender gender, LocalDate dateOfBirth,
                                     String addressLine, String city, String postalCode, String country,
                                     PreferredLanguage preferredLanguage, String timezone, UUID profilePictureId) {
        String phone = phoneNumber == null ? user.getPhoneNumber() : PhoneNumbers.normalize(phoneNumber);
        if (phoneVerificationEnabled && (!user.isPhoneVerified() || phone == null || !phone.equals(user.getPhoneNumber()))) {
            throw new com.transcetamol.userservice.exception.PhoneVerificationException(
                    org.springframework.http.HttpStatus.CONFLICT, "PHONE_NOT_VERIFIED", "Verify this phone number before completing your profile.");
        }
        if (!java.util.Objects.equals(phone, user.getPhoneNumber())) {
            user.setPhoneNumber(phone);
            user.setPhoneVerified(false);
        }
        if (gender != null) {
            user.setGender(gender);
        }
        if (dateOfBirth != null) {
            user.setDateOfBirth(dateOfBirth);
        }
        if (addressLine != null) {
            user.setAddressLine(addressLine);
        }
        if (city != null) {
            user.setCity(city);
        }
        if (postalCode != null) {
            user.setPostalCode(postalCode);
        }
        if (country != null) {
            user.setCountry(country);
        }
        if (preferredLanguage != null) {
            user.setPreferredLanguage(preferredLanguage);
        }
        if (timezone != null) {
            user.setTimezone(timezone);
        }
        if (profilePictureId != null) {
            user.setProfilePictureId(profilePictureId);
        }
    }

    private void markProfileCompleted(User user) {
        user.setProfileCompleted(true);
        updateRegistrationStatus(user);
    }

    public UserResponse getUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        return mapToUserResponse(user);
    }

    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        return mapToUserResponse(user);
    }

    public UserSummaryResponse getUserSummary(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        return mapToUserSummaryResponse(user);
    }

    @Transactional
    public UserResponse updateUserProfile(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getPhoneNumber() != null) {
            String phone = PhoneNumbers.normalize(request.getPhoneNumber());
            if (!phone.equals(user.getPhoneNumber())) {
                user.setPhoneNumber(phone);
                user.setPhoneVerified(false);
                updateRegistrationStatus(user);
            }
        }
        if (request.getAddressLine() != null) {
            user.setAddressLine(request.getAddressLine());
        }
        if (request.getCity() != null) {
            user.setCity(request.getCity());
        }
        if (request.getPostalCode() != null) {
            user.setPostalCode(request.getPostalCode());
        }
        if (request.getCountry() != null) {
            user.setCountry(request.getCountry());
        }
        if (request.getPreferredLanguage() != null) {
            user.setPreferredLanguage(request.getPreferredLanguage());
        }
        if (request.getTimezone() != null) {
            user.setTimezone(request.getTimezone());
        }

        userRepository.save(user);
        return mapToUserResponse(user);
    }

    @Transactional
    public void updateProfilePictureId(UUID userId, UUID profilePictureId) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        user.setProfilePictureId(profilePictureId);
        userRepository.save(user);
    }

    public List<UserResponse> searchUsers(String query) {
        if (query == null || query.isBlank()) {
            throw new UserValidationException("Search query is required");
        }
        String q = query.trim();
        List<User> users = userRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrCityContainingIgnoreCase(
                        q, q, q);
        return users.stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    public List<UserSummaryResponse> getUsersBatch(List<UUID> userIds) {
        List<User> users = userRepository.findAllById(userIds);
        return users.stream()
                .map(this::mapToUserSummaryResponse)
                .collect(Collectors.toList());
    }

    public boolean userExists(UUID userId) {
        return userRepository.existsById(userId);
    }

    // ==================== DOCTOR PROFILE MANAGEMENT ====================

    public DoctorProfileResponse getDoctorProfile(UUID doctorId) {
        DoctorProfile doctorProfile = doctorProfileRepository.findByUserId(doctorId)
                .orElseThrow(() -> new UserNotFoundException("Doctor profile not found for user id: " + doctorId));
        return mapToDoctorProfileResponse(doctorProfile);
    }

    public DoctorProfileResponse getDoctorProfileById(UUID profileId) {
        DoctorProfile doctorProfile = doctorProfileRepository.findById(profileId)
                .orElseThrow(() -> new UserNotFoundException("Doctor profile not found with id: " + profileId));
        return mapToDoctorProfileResponse(doctorProfile);
    }

    @Transactional(readOnly = true)
    public List<DoctorSummaryResponse> getDoctorSummaries(Set<UUID> doctorIds) {
        if (doctorIds.isEmpty()) {
            return List.of();
        }
        return doctorProfileRepository.findSummariesByUserIds(doctorIds);
    }

    public DoctorPublicResponse getDoctorPublicProfile(UUID doctorId) {
        DoctorProfile doctorProfile = doctorProfileRepository.findByUserId(doctorId)
                .orElseThrow(() -> new UserNotFoundException("Doctor profile not found for user id: " + doctorId));
        User user = userRepository.findById(doctorId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + doctorId));
        return mapToDoctorPublicResponse(doctorProfile, user);
    }

    public List<DoctorPublicResponse> getAllDoctors() {
        List<DoctorProfile> doctorProfiles = doctorProfileRepository.findAll();
        List<UUID> userIds = doctorProfiles.stream()
                .map(DoctorProfile::getUserId)
                .collect(Collectors.toList());
        Map<UUID, User> userMap = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return doctorProfiles.stream()
                .map(dp -> {
                    User user = userMap.get(dp.getUserId());
                    return mapToDoctorPublicResponse(dp, user);
                })
                .collect(Collectors.toList());
    }

    public List<DoctorPublicResponse> searchDoctors(String specialty, String consultationMode, Integer minExperience) {
        return searchDoctors(null, specialty, consultationMode, minExperience);
    }

    public List<DoctorPublicResponse> searchDoctors(String name, String specialty, String consultationMode, Integer minExperience) {
        List<DoctorProfile> results = doctorProfileRepository.findAll();

        if (specialty != null && !specialty.isBlank()) {
            Specialty spec = specialtyRepository.findByName(specialty)
                    .orElseThrow(() -> new UserNotFoundException("Specialty not found: " + specialty));
            UUID specId = spec.getId();
            results = results.stream()
                    .filter(dp -> specId.equals(dp.getSpecialtyId()))
                    .collect(Collectors.toList());
        }
        if (consultationMode != null && !consultationMode.isBlank()) {
            ConsultationMode mode;
            try {
                mode = ConsultationMode.valueOf(consultationMode.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new UserValidationException("Invalid consultation mode: " + consultationMode);
            }
            results = results.stream()
                    .filter(dp -> dp.getConsultationMode() != null
                            && (mode == ConsultationMode.BOTH || mode == dp.getConsultationMode()))
                    .collect(Collectors.toList());
        }
        if (minExperience != null) {
            results = results.stream()
                    .filter(dp -> dp.getYearsExperience() != null && dp.getYearsExperience() >= minExperience)
                    .collect(Collectors.toList());
        }

        List<UUID> userIds = results.stream()
                .map(DoctorProfile::getUserId)
                .collect(Collectors.toList());
        Map<UUID, User> userMap = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        String normalizedName = name == null ? "" : name.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        if (!normalizedName.isEmpty()) {
            results = results.stream()
                    .filter(dp -> {
                        User doctor = userMap.get(dp.getUserId());
                        if (doctor == null) {
                            return false;
                        }
                        String fullName = (java.util.Objects.toString(doctor.getFirstName(), "") + " "
                                + java.util.Objects.toString(doctor.getLastName(), ""))
                                .strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
                        return fullName.contains(normalizedName);
                    })
                    .collect(Collectors.toList());
        }

        return results.stream()
                .map(dp -> {
                    User user = userMap.get(dp.getUserId());
                    return mapToDoctorPublicResponse(dp, user);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public DoctorProfileResponse updateDoctorProfile(UUID userId, UpdateDoctorProfileRequest request) {
        DoctorProfile doctorProfile = doctorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Doctor profile not found for user id: " + userId));

        if (request.getSpecialtyId() != null) {
            if (!specialtyRepository.existsById(request.getSpecialtyId())) {
                throw new UserNotFoundException("Specialty not found with id: " + request.getSpecialtyId());
            }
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
        if (request.getConsultationMode() != null) {
            doctorProfile.setConsultationMode(request.getConsultationMode());
        }

        return mapToDoctorProfileResponse(doctorProfileRepository.saveAndFlush(doctorProfile));
    }

    // ==================== PATIENT PROFILE MANAGEMENT ====================

    public PatientProfileResponse getPatientProfile(UUID patientId) {
        PatientProfile patientProfile = patientProfileRepository.findByUserId(patientId)
                .orElseThrow(() -> new UserNotFoundException("Patient profile not found for user id: " + patientId));
        return mapToPatientProfileResponse(patientProfile);
    }

    @Transactional
    public PatientProfileResponse updatePatientProfile(UUID userId, UpdatePatientProfileRequest request) {
        PatientProfile patientProfile = patientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Patient profile not found for user id: " + userId));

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

        return mapToPatientProfileResponse(patientProfileRepository.saveAndFlush(patientProfile));
    }

    // ==================== DOCTOR-PATIENT RELATIONSHIPS ====================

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
        doctorPatient.setStatus(DoctorPatientStatus.ENDED);
        doctorPatient.setEndedAt(LocalDateTime.now());
        doctorPatientRepository.save(doctorPatient);
    }

    public List<DoctorPatientResponse> getDoctorPatients(UUID doctorId) {
        List<DoctorPatient> assignments = doctorPatientRepository.findByDoctorIdAndStatusIsNotNull(doctorId);
        List<UUID> patientIds = assignments.stream()
                .map(DoctorPatient::getPatientId)
                .collect(Collectors.toList());
        Map<UUID, User> patientMap = userRepository.findAllById(patientIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return assignments.stream()
                .map(dp -> {
                    User patient = patientMap.get(dp.getPatientId());
                    String firstname = patient != null ? patient.getFirstName() : null;
                    String lastname = patient != null ? patient.getLastName() : null;
                    return new DoctorPatientResponse(
                            dp.getDoctorId(), dp.getPatientId(),
                            firstname, lastname,
                            dp.getPrimaryDoctor(), dp.getStatus(), dp.getAssignedAt());
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PatientDoctorResponse> getPatientDoctors(
            UUID patientId,
            DoctorPatientStatus status) {
        List<DoctorPatient> assignments = status == null
                ? doctorPatientRepository.findByPatientIdAndStatusIsNotNull(patientId)
                : doctorPatientRepository.findByPatientIdAndStatus(patientId, status);

        return assignments.stream()
                .map(assignment -> new PatientDoctorResponse(
                        getDoctorPublicProfile(assignment.getDoctorId()),
                        assignment.getPrimaryDoctor(),
                        assignment.getStatus(),
                        assignment.getAssignedAt()
                ))
                .collect(Collectors.toList());
    }

    // ==================== RESPONSIBLE-PATIENT RELATIONSHIPS ====================

    @Transactional
    public void assignResponsibleToPatient(UUID responsibleId, UUID patientId,
                                           ResponsibleRelationship relationship) {
        if (!responsibleProfileRepository.existsByUserId(responsibleId)) {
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

    // ==================== DOCTOR-SECRETARY RELATIONSHIPS ====================

    @Transactional
    public void assignSecretaryToDoctor(UUID doctorId, UUID secretaryId) {
        if (!doctorProfileRepository.existsByUserId(doctorId)) {
            throw new UserNotFoundException("Doctor profile not found for user id: " + doctorId);
        }
        if (!secretaryProfileRepository.existsByUserId(secretaryId)) {
            throw new UserNotFoundException("Secretary profile not found for user id: " + secretaryId);
        }

        DoctorSecretary existing = doctorSecretaryRepository
                .findByDoctorIdAndSecretaryId(doctorId, secretaryId).orElse(null);
        if (existing != null) {
            throw new DuplicateResourceException(
                    "Secretary " + secretaryId + " is already assigned to doctor " + doctorId);
        }

        DoctorSecretary doctorSecretary = new DoctorSecretary(doctorId, secretaryId,
                DoctorSecretaryStatus.ACTIVE, null);
        doctorSecretaryRepository.save(doctorSecretary);
    }

    @Transactional
    public void removeSecretaryFromDoctor(UUID doctorId, UUID secretaryId) {
        DoctorSecretary doctorSecretary = doctorSecretaryRepository
                .findByDoctorIdAndSecretaryId(doctorId, secretaryId)
                .orElseThrow(() -> new UserNotFoundException(
                        "Assignment not found for doctor " + doctorId + " and secretary " + secretaryId));

        doctorSecretary.setStatus(DoctorSecretaryStatus.ENDED);
        doctorSecretary.setEndedAt(LocalDateTime.now());
        doctorSecretaryRepository.save(doctorSecretary);
    }

    public List<DoctorSecretaryResponse> getDoctorSecretaries(UUID doctorId) {
        List<DoctorSecretary> assignments = doctorSecretaryRepository.findByDoctorId(doctorId);
        List<UUID> secretaryIds = assignments.stream()
                .map(DoctorSecretary::getSecretaryId)
                .collect(Collectors.toList());
        Map<UUID, User> secretaryMap = userRepository.findAllById(secretaryIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return assignments.stream()
                .map(ds -> {
                    User secretary = secretaryMap.get(ds.getSecretaryId());
                    String firstname = secretary != null ? secretary.getFirstName() : null;
                    String lastname = secretary != null ? secretary.getLastName() : null;
                    return new DoctorSecretaryResponse(
                            ds.getDoctorId(), ds.getSecretaryId(),
                            firstname, lastname,
                            ds.getStatus(), ds.getAssignedAt());
                })
                .collect(Collectors.toList());
    }

    public List<DoctorSecretaryResponse> getSecretaryDoctors(UUID secretaryId) {
        List<DoctorSecretary> assignments = doctorSecretaryRepository.findBySecretaryId(secretaryId);
        List<UUID> doctorIds = assignments.stream()
                .map(DoctorSecretary::getDoctorId)
                .collect(Collectors.toList());
        Map<UUID, User> doctorMap = userRepository.findAllById(doctorIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return assignments.stream()
                .map(ds -> {
                    User doctor = doctorMap.get(ds.getDoctorId());
                    String firstname = doctor != null ? doctor.getFirstName() : null;
                    String lastname = doctor != null ? doctor.getLastName() : null;
                    return new DoctorSecretaryResponse(
                            ds.getDoctorId(), ds.getSecretaryId(),
                            firstname, lastname,
                            ds.getStatus(), ds.getAssignedAt());
                })
                .collect(Collectors.toList());
    }

    // ==================== SPECIALTY MANAGEMENT ====================

    public List<SpecialtyResponse> getAllSpecialties() {
        return specialtyRepository.findByIsActiveTrue().stream()
                .sorted(Comparator.comparing(Specialty::getDisplayOrder,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Specialty::getName))
                .map(this::mapToSpecialtyResponse)
                .collect(Collectors.toList());
    }

    public SpecialtyResponse getSpecialtyById(UUID specialtyId) {
        Specialty specialty = specialtyRepository.findById(specialtyId)
                .orElseThrow(() -> new UserNotFoundException("Specialty not found with id: " + specialtyId));
        return mapToSpecialtyResponse(specialty);
    }

    @Transactional
    public SpecialtyResponse createSpecialty(CreateSpecialtyRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new UserValidationException("Specialty name is required");
        }
        if (specialtyRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Specialty name already exists: " + request.getName());
        }

        Specialty specialty = new Specialty(
                request.getName(),
                request.getDescription(),
                request.getDisplayOrder(),
                request.getIsActive() != null ? request.getIsActive() : true
        );
        specialtyRepository.save(specialty);
        return mapToSpecialtyResponse(specialty);
    }

    // ==================== INTERNAL APIs ====================

    public boolean doctorExists(UUID doctorId) {
        return doctorProfileRepository.existsByUserId(doctorId);
    }

    public boolean patientExists(UUID patientId) {
        return patientProfileRepository.existsByUserId(patientId);
    }

    public DoctorProfileResponse getInternalDoctorProfile(UUID doctorId) {
        DoctorProfile doctorProfile = doctorProfileRepository.findByUserId(doctorId)
                .orElseThrow(() -> new UserNotFoundException("Doctor profile not found for user id: " + doctorId));
        return mapToDoctorProfileResponse(doctorProfile);
    }

    public PatientProfileResponse getInternalPatientProfile(UUID patientId) {
        PatientProfile patientProfile = patientProfileRepository.findByUserId(patientId)
                .orElseThrow(() -> new UserNotFoundException("Patient profile not found for user id: " + patientId));
        return mapToPatientProfileResponse(patientProfile);
    }

    public boolean isDoctorPatientRelationshipActive(UUID doctorId, UUID patientId) {
        return doctorPatientRepository.existsByDoctorIdAndPatientIdAndStatus(
                doctorId, patientId, DoctorPatientStatus.ACTIVE);
    }

    // ==================== MAPPING HELPERS ====================

    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getGender(),
                user.getDateOfBirth(),
                user.getAddressLine(),
                user.getCity(),
                user.getPostalCode(),
                user.getCountry(),
                user.getPreferredLanguage(),
                user.getTimezone(),
                user.getProfilePictureId(),
                user.getRegistrationStatus(),
                user.isEmailVerified(),
                user.isPhoneVerified(),
                user.isProfileCompleted(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private UserSummaryResponse mapToUserSummaryResponse(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getProfilePictureId()
        );
    }

    private DoctorProfileResponse mapToDoctorProfileResponse(DoctorProfile doctorProfile) {
        String specialtyName = null;
        if (doctorProfile.getSpecialtyId() != null) {
            specialtyName = specialtyRepository.findById(doctorProfile.getSpecialtyId())
                    .map(Specialty::getName)
                    .orElse(null);
        }
        return new DoctorProfileResponse(
                doctorProfile.getId(),
                doctorProfile.getUserId(),
                doctorProfile.getSpecialtyId(),
                specialtyName,
                doctorProfile.getLicenseNumber(),
                doctorProfile.getYearsExperience(),
                doctorProfile.getBiography(),
                doctorProfile.getOfficeAddress(),
                doctorProfile.getConsultationMode(),
                doctorProfile.getCreatedAt(),
                doctorProfile.getUpdatedAt()
        );
    }

    private DoctorPublicResponse mapToDoctorPublicResponse(DoctorProfile doctorProfile, User user) {
        String specialtyName = null;
        if (doctorProfile.getSpecialtyId() != null) {
            specialtyName = specialtyRepository.findById(doctorProfile.getSpecialtyId())
                    .map(Specialty::getName)
                    .orElse(null);
        }
        return new DoctorPublicResponse(
                doctorProfile.getId(),
                doctorProfile.getUserId(),
                user != null ? user.getFirstName() : null,
                user != null ? user.getLastName() : null,
                specialtyName,
                doctorProfile.getYearsExperience(),
                doctorProfile.getBiography(),
                doctorProfile.getOfficeAddress(),
                doctorProfile.getConsultationMode(),
                user != null ? user.getProfilePictureId() : null
        );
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

    private SpecialtyResponse mapToSpecialtyResponse(Specialty specialty) {
        return new SpecialtyResponse(
                specialty.getId(),
                specialty.getName(),
                specialty.getDescription(),
                specialty.getDisplayOrder(),
                specialty.getIsActive()
        );
    }
}
