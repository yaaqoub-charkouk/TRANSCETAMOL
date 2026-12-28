package com.transcetamol.doctorverificationservice.repository;

import com.transcetamol.doctorverificationservice.models.DoctorVerification;
import com.transcetamol.doctorverificationservice.models.enums.DoctorAccessSyncStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoctorVerificationRepository extends JpaRepository<DoctorVerification, UUID> {

    Optional<DoctorVerification> findByDoctorUserId(UUID doctorUserId);

    long countByAccessSyncStatus(DoctorAccessSyncStatus status);

    List<DoctorVerification> findTop5ByAccessSyncStatusOrderByUpdatedAtDescIdAsc(DoctorAccessSyncStatus status);

    boolean existsByDoctorUserId(UUID doctorUserId);

    List<DoctorVerification> findAllByDoctorUserIdIn(Collection<UUID> doctorUserIds);

    Optional<DoctorVerification> findByNormalizedLicenseNumber(String normalizedLicenseNumber);
}