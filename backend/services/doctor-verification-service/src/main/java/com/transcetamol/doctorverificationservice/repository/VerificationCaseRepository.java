package com.transcetamol.doctorverificationservice.repository;

import com.transcetamol.doctorverificationservice.models.VerificationCase;
import com.transcetamol.doctorverificationservice.models.enums.VerificationCaseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VerificationCaseRepository extends JpaRepository<VerificationCase, UUID> {

    Optional<VerificationCase> findByIdAndDoctorUserId(UUID id, UUID doctorUserId);

    Optional<VerificationCase> findByDoctorUserIdAndStatus(UUID doctorUserId, VerificationCaseStatus status);

    boolean existsByDoctorUserIdAndStatus(UUID doctorUserId, VerificationCaseStatus status);

    Page<VerificationCase> findByDoctorUserId(UUID doctorUserId, Pageable pageable);

    List<VerificationCase> findByDoctorUserIdOrderByOpenedAtDesc(UUID doctorUserId);
}