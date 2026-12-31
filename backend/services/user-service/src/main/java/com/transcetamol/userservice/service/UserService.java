package com.transcetamol.userservice.service;

import com.transcetamol.userservice.dto.CreateUserProfileRequest;
import com.transcetamol.userservice.dto.UpdateUserRequest;
import com.transcetamol.userservice.dto.UserResponse;
import com.transcetamol.userservice.dto.UserSummaryResponse;
import com.transcetamol.userservice.models.AdminProfile;
import com.transcetamol.userservice.models.DoctorProfile;
import com.transcetamol.userservice.models.MedicalFolderProvisioning;
import com.transcetamol.userservice.models.PatientProfile;
import com.transcetamol.userservice.models.ResponsibleProfile;
import com.transcetamol.userservice.models.SecretaryProfile;
import com.transcetamol.userservice.models.User;
import com.transcetamol.userservice.models.enums.RegistrationStatus;
import com.transcetamol.userservice.models.enums.Role;
import com.transcetamol.userservice.exception.DuplicateResourceException;
import com.transcetamol.userservice.exception.UserNotFoundException;
import com.transcetamol.userservice.exception.UserValidationException;
import com.transcetamol.userservice.repository.AdminProfileRepository;
import com.transcetamol.userservice.repository.DoctorProfileRepository;
import com.transcetamol.userservice.repository.MedicalFolderProvisioningRepository;
import com.transcetamol.userservice.repository.PatientProfileRepository;
import com.transcetamol.userservice.repository.ResponsibleProfileRepository;
import com.transcetamol.userservice.repository.SecretaryProfileRepository;
import com.transcetamol.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/** creates accounts and manages  user details and verification flags */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final MedicalFolderProvisioningRepository medicalFolderProvisioningRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final ResponsibleProfileRepository responsibleProfileRepository;
    private final SecretaryProfileRepository secretaryProfileRepository;
    private final AdminProfileRepository adminProfileRepository;
    private final UserProfileRules userProfileRules;

    public UserService(UserRepository userRepository,
                       MedicalFolderProvisioningRepository medicalFolderProvisioningRepository,
                       DoctorProfileRepository doctorProfileRepository,
                       PatientProfileRepository patientProfileRepository,
                       ResponsibleProfileRepository responsibleProfileRepository,
                       SecretaryProfileRepository secretaryProfileRepository,
                       AdminProfileRepository adminProfileRepository,
                       UserProfileRules userProfileRules) {
        this.userRepository = userRepository;
        this.medicalFolderProvisioningRepository = medicalFolderProvisioningRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.responsibleProfileRepository = responsibleProfileRepository;
        this.secretaryProfileRepository = secretaryProfileRepository;
        this.adminProfileRepository = adminProfileRepository;
        this.userProfileRules = userProfileRules;
    }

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

    @Transactional
    public UUID createDependentPatient(String firstName, String lastName, java.time.LocalDate dateOfBirth) {
        User child = new User();
        child.setId(UUID.randomUUID());
        child.setFirstName(firstName.trim());
        child.setLastName(lastName.trim());
        child.setDateOfBirth(dateOfBirth);
        userRepository.save(child);
        patientProfileRepository.save(new PatientProfile(child.getId()));
        medicalFolderProvisioningRepository.save(new MedicalFolderProvisioning(child.getId()));
        return child.getId();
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

    @Transactional
    public void setEmailVerified(UUID userId, boolean verified) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        user.setEmailVerified(verified);
        userProfileRules.updateRegistrationStatus(user);
        userRepository.save(user);
    }

    @Transactional
    public void setPhoneVerified(UUID userId, boolean verified) {
        if (verified) throw new UserValidationException("Use the SMS verification check endpoint to verify a phone.");
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        user.setPhoneVerified(verified);
        userProfileRules.updateRegistrationStatus(user);
        userRepository.save(user);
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
                userProfileRules.updateRegistrationStatus(user);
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
        return searchUsers(query, null);
    }

    public List<UserResponse> searchUsers(String query, String role) {
        if (query == null || query.isBlank()) {
            throw new UserValidationException("Search query is required");
        }
        String q = query.trim();
        List<User> users;
        if (role == null) {
            users = userRepository
                    .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrCityContainingIgnoreCase(
                            q, q, q);
        } else {
            Role selectedRole;
            try {
                selectedRole = Role.fromValue(role);
            } catch (IllegalArgumentException exception) {
                throw new UserValidationException(exception.getMessage());
            }
            users = userRepository.searchByNameAndRole(q, selectedRole.name());
        }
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
}
