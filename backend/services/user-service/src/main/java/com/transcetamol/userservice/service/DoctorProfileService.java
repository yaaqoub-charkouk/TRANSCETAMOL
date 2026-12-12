package com.transcetamol.userservice.service;

import com.transcetamol.userservice.dto.DoctorProfileResponse;
import com.transcetamol.userservice.dto.DoctorPublicResponse;
import com.transcetamol.userservice.dto.DoctorSummaryResponse;
import com.transcetamol.userservice.dto.UpdateDoctorProfileRequest;
import com.transcetamol.userservice.models.DoctorProfile;
import com.transcetamol.userservice.models.Specialty;
import com.transcetamol.userservice.models.User;
import com.transcetamol.userservice.models.enums.ConsultationMode;
import com.transcetamol.userservice.exception.UserNotFoundException;
import com.transcetamol.userservice.exception.UserValidationException;
import com.transcetamol.userservice.repository.DoctorProfileRepository;
import com.transcetamol.userservice.repository.SpecialtyRepository;
import com.transcetamol.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** CRUD doctor profiles */
@Service
public class DoctorProfileService {

    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final SpecialtyRepository specialtyRepository;

    public DoctorProfileService(UserRepository userRepository,
                                DoctorProfileRepository doctorProfileRepository,
                                SpecialtyRepository specialtyRepository) {
        this.userRepository = userRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.specialtyRepository = specialtyRepository;
    }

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

    public boolean doctorExists(UUID doctorId) {
        return doctorProfileRepository.existsByUserId(doctorId);
    }

    public DoctorProfileResponse getInternalDoctorProfile(UUID doctorId) {
        DoctorProfile doctorProfile = doctorProfileRepository.findByUserId(doctorId)
                .orElseThrow(() -> new UserNotFoundException("Doctor profile not found for user id: " + doctorId));
        return mapToDoctorProfileResponse(doctorProfile);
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
}
