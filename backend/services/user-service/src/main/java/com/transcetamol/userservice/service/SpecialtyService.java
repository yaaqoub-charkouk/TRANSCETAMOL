package com.transcetamol.userservice.service;

import com.transcetamol.userservice.dto.CreateSpecialtyRequest;
import com.transcetamol.userservice.dto.SpecialtyResponse;
import com.transcetamol.userservice.models.Specialty;
import com.transcetamol.userservice.exception.DuplicateResourceException;
import com.transcetamol.userservice.exception.UserNotFoundException;
import com.transcetamol.userservice.exception.UserValidationException;
import com.transcetamol.userservice.repository.SpecialtyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/** create and manage medical specialties  */
@Service
public class SpecialtyService {

    private final SpecialtyRepository specialtyRepository;

    public SpecialtyService(SpecialtyRepository specialtyRepository) {
        this.specialtyRepository = specialtyRepository;
    }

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
