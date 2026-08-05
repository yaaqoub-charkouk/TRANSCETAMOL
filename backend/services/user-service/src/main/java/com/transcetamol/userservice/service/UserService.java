package com.transcetamol.userservice.service;

import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.models.*;
import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import com.transcetamol.userservice.models.enums.DoctorSecretaryStatus;
import com.transcetamol.userservice.exception.DuplicateResourceException;
import com.transcetamol.userservice.exception.UserNotFoundException;
import com.transcetamol.userservice.exception.UserValidationException;
import com.transcetamol.userservice.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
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
    public UUID createUserProfile(CreateUserRequest request) {
        validateCreateUserRequest(request);

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already in use: " + request.getEmail());
        }

        User user = new User(
                request.getFirstname(),
                request.getLastname(),
                request.getEmail(),
                request.getPhoneNumber(),
                request.getGender(),
                request.getDateOfBirth(),
                request.getAddressLine(),
                request.getCity(),
                request.getPostalCode(),
                request.getCountry(),
                request.getPreferredLanguage(),
                request.getTimezone(),
                null
        );

        userRepository.save(user);

        switch (request.getProfileType().toUpperCase()) {
            case "DOCTOR":
                if (doctorProfileRepository.existsByLicenseNumber(request.getLicenseNumber())) {
                    throw new DuplicateResourceException("License number already in use: " + request.getLicenseNumber());
                }
                DoctorProfile doctorProfile = new DoctorProfile(
                        user.getId(),
                        request.getSpecialtyId(),
                        request.getLicenseNumber(),
                        request.getYearsExperience(),
                        request.getBiography(),
                        request.getOfficeAddress(),
                        request.getConsultationMode()
                );
                doctorProfileRepository.save(doctorProfile);
                break;

            case "PATIENT":
                PatientProfile patientProfile = new PatientProfile(
                        user.getId(),
                        request.getBloodType(),
                        request.getEmergencyContactName(),
                        request.getEmergencyContactPhone(),
                        request.getEmergencyContactRelationship()
                );
                patientProfileRepository.save(patientProfile);
                break;

            case "RESPONSIBLE":
                ResponsibleProfile responsibleProfile = new ResponsibleProfile(user.getId());
                responsibleProfileRepository.save(responsibleProfile);
                break;

            case "SECRETARY":
                SecretaryProfile secretaryProfile = new SecretaryProfile(user.getId());
                secretaryProfileRepository.save(secretaryProfile);
                break;

            case "ADMIN":
                AdminProfile adminProfile = new AdminProfile(user.getId());
                adminProfileRepository.save(adminProfile);
                break;

            default:
                throw new UserValidationException("Invalid profile type: " + request.getProfileType());
        }

        return user.getId();
    }

    private void validateCreateUserRequest(CreateUserRequest request) {
        if (request.getProfileType() == null || request.getProfileType().isBlank()) {
            throw new UserValidationException("Profile type is required");
        }
        String profileType = request.getProfileType().toUpperCase();
        if (!List.of("DOCTOR", "PATIENT", "RESPONSIBLE", "SECRETARY", "ADMIN").contains(profileType)) {
            throw new UserValidationException("Invalid profile type: " + request.getProfileType());
        }
        if (request.getFirstname() == null || request.getFirstname().isBlank()) {
            throw new UserValidationException("First name is required");
        }
        if (request.getLastname() == null || request.getLastname().isBlank()) {
            throw new UserValidationException("Last name is required");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new UserValidationException("Email is required");
        }
        if (request.getGender() == null) {
            throw new UserValidationException("Gender is required");
        }
        if (request.getDateOfBirth() == null) {
            throw new UserValidationException("Date of birth is required");
        }
        if (request.getPreferredLanguage() == null) {
            throw new UserValidationException("Preferred language is required");
        }

        if ("DOCTOR".equals(profileType)) {
            if (request.getLicenseNumber() == null || request.getLicenseNumber().isBlank()) {
                throw new UserValidationException("License number is required for doctor profiles");
            }
            if (request.getConsultationMode() == null) {
                throw new UserValidationException("Consultation mode is required for doctor profiles");
            }
            if (request.getSpecialtyId() != null && !specialtyRepository.existsById(request.getSpecialtyId())) {
                throw new UserNotFoundException("Specialty not found with id: " + request.getSpecialtyId());
            }
        }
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
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        if (request.getFirstname() != null) {
            user.setFirstname(request.getFirstname());
        }
        if (request.getLastname() != null) {
            user.setLastname(request.getLastname());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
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
        User user = userRepository.findById(userId)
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
                .findByFirstnameContainingIgnoreCaseOrLastnameContainingIgnoreCaseOrCityContainingIgnoreCase(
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
            com.transcetamol.userservice.models.enums.ConsultationMode mode;
            try {
                mode = com.transcetamol.userservice.models.enums.ConsultationMode.valueOf(consultationMode.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new UserValidationException("Invalid consultation mode: " + consultationMode);
            }
            results = results.stream()
                    .filter(dp -> mode.equals(dp.getConsultationMode()))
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

        return results.stream()
                .map(dp -> {
                    User user = userMap.get(dp.getUserId());
                    return mapToDoctorPublicResponse(dp, user);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateDoctorProfile(UUID userId, UpdateDoctorProfileRequest request) {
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

        doctorProfileRepository.save(doctorProfile);
    }

    // ==================== PATIENT PROFILE MANAGEMENT ====================

    public PatientProfileResponse getPatientProfile(UUID patientId) {
        PatientProfile patientProfile = patientProfileRepository.findByUserId(patientId)
                .orElseThrow(() -> new UserNotFoundException("Patient profile not found for user id: " + patientId));
        return mapToPatientProfileResponse(patientProfile);
    }

    @Transactional
    public void updatePatientProfile(UUID userId, UpdatePatientProfileRequest request) {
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

        patientProfileRepository.save(patientProfile);
    }

    // ==================== DOCTOR-PATIENT RELATIONSHIPS ====================

    @Transactional
    public void assignPatientToDoctor(UUID doctorId, UUID patientId, Boolean primaryDoctor) {
        if (!doctorProfileRepository.existsByUserId(doctorId)) {
            throw new UserNotFoundException("Doctor profile not found for user id: " + doctorId);
        }
        if (!patientProfileRepository.existsByUserId(patientId)) {
            throw new UserNotFoundException("Patient profile not found for user id: " + patientId);
        }

        DoctorPatient existing = doctorPatientRepository.findByDoctorIdAndPatientId(doctorId, patientId).orElse(null);
        if (existing != null) {
            throw new DuplicateResourceException(
                    "Patient " + patientId + " is already assigned to doctor " + doctorId);
        }

        DoctorPatient doctorPatient = new DoctorPatient(doctorId, patientId, primaryDoctor,
                DoctorPatientStatus.ACTIVE, null);
        doctorPatientRepository.save(doctorPatient);
    }

    @Transactional
    public void removePatientFromDoctor(UUID doctorId, UUID patientId) {
        DoctorPatient doctorPatient = doctorPatientRepository.findByDoctorIdAndPatientId(doctorId, patientId)
                .orElseThrow(() -> new UserNotFoundException(
                        "Assignment not found for doctor " + doctorId + " and patient " + patientId));

        doctorPatient.setStatus(DoctorPatientStatus.ENDED);
        doctorPatient.setEndedAt(LocalDateTime.now());
        doctorPatientRepository.save(doctorPatient);
    }

    public List<DoctorPatientResponse> getDoctorPatients(UUID doctorId) {
        List<DoctorPatient> assignments = doctorPatientRepository.findByDoctorId(doctorId);
        List<UUID> patientIds = assignments.stream()
                .map(DoctorPatient::getPatientId)
                .collect(Collectors.toList());
        Map<UUID, User> patientMap = userRepository.findAllById(patientIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return assignments.stream()
                .map(dp -> {
                    User patient = patientMap.get(dp.getPatientId());
                    String firstname = patient != null ? patient.getFirstname() : null;
                    String lastname = patient != null ? patient.getLastname() : null;
                    return new DoctorPatientResponse(
                            dp.getDoctorId(), dp.getPatientId(),
                            firstname, lastname,
                            dp.getPrimaryDoctor(), dp.getStatus(), dp.getAssignedAt());
                })
                .collect(Collectors.toList());
    }

    public List<DoctorPatientResponse> getPatientDoctors(UUID patientId) {
        List<DoctorPatient> assignments = doctorPatientRepository.findByPatientId(patientId);
        List<UUID> doctorIds = assignments.stream()
                .map(DoctorPatient::getDoctorId)
                .collect(Collectors.toList());
        Map<UUID, User> doctorMap = userRepository.findAllById(doctorIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return assignments.stream()
                .map(dp -> {
                    User doctor = doctorMap.get(dp.getDoctorId());
                    String firstname = doctor != null ? doctor.getFirstname() : null;
                    String lastname = doctor != null ? doctor.getLastname() : null;
                    return new DoctorPatientResponse(
                            dp.getDoctorId(), dp.getPatientId(),
                            firstname, lastname,
                            dp.getPrimaryDoctor(), dp.getStatus(), dp.getAssignedAt());
                })
                .collect(Collectors.toList());
    }

    // ==================== RESPONSIBLE-PATIENT RELATIONSHIPS ====================

    @Transactional
    public void assignResponsibleToPatient(UUID responsibleId, UUID patientId,
                                           com.transcetamol.userservice.models.enums.ResponsibleRelationship relationship) {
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
                    String firstname = patient != null ? patient.getFirstname() : null;
                    String lastname = patient != null ? patient.getLastname() : null;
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
                    String firstname = responsible != null ? responsible.getFirstname() : null;
                    String lastname = responsible != null ? responsible.getLastname() : null;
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
                    String firstname = secretary != null ? secretary.getFirstname() : null;
                    String lastname = secretary != null ? secretary.getLastname() : null;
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
                    String firstname = doctor != null ? doctor.getFirstname() : null;
                    String lastname = doctor != null ? doctor.getLastname() : null;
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

    // ==================== MAPPING HELPERS ====================

    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstname(),
                user.getLastname(),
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
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private UserSummaryResponse mapToUserSummaryResponse(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getFirstname(),
                user.getLastname(),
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
                user != null ? user.getFirstname() : null,
                user != null ? user.getLastname() : null,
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
