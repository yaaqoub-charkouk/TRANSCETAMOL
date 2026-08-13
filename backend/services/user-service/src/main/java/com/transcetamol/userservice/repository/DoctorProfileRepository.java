package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.models.DoctorProfile;
import com.transcetamol.userservice.models.enums.ConsultationMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, UUID> {
    Optional<DoctorProfile> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);
    boolean existsByLicenseNumber(String licenseNumber);
    boolean existsByLicenseNumberAndUserIdNot(String licenseNumber, UUID userId);
    List<DoctorProfile> findBySpecialtyId(UUID specialtyId);
    List<DoctorProfile> findByConsultationMode(ConsultationMode mode);
    List<DoctorProfile> findByYearsExperienceGreaterThanEqual(Integer years);
}
