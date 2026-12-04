package com.transcetamol.userservice.service;

import com.transcetamol.userservice.dto.DoctorSecretaryResponse;
import com.transcetamol.userservice.models.DoctorSecretary;
import com.transcetamol.userservice.models.User;
import com.transcetamol.userservice.models.enums.DoctorSecretaryStatus;
import com.transcetamol.userservice.exception.DuplicateResourceException;
import com.transcetamol.userservice.exception.UserNotFoundException;
import com.transcetamol.userservice.repository.DoctorProfileRepository;
import com.transcetamol.userservice.repository.DoctorSecretaryRepository;
import com.transcetamol.userservice.repository.SecretaryProfileRepository;
import com.transcetamol.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** manages assignments between doctors and secretaries */
@Service
public class DoctorSecretaryService {

    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final SecretaryProfileRepository secretaryProfileRepository;
    private final DoctorSecretaryRepository doctorSecretaryRepository;

    public DoctorSecretaryService(UserRepository userRepository,
                                  DoctorProfileRepository doctorProfileRepository,
                                  SecretaryProfileRepository secretaryProfileRepository,
                                  DoctorSecretaryRepository doctorSecretaryRepository) {
        this.userRepository = userRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.secretaryProfileRepository = secretaryProfileRepository;
        this.doctorSecretaryRepository = doctorSecretaryRepository;
    }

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
}
