package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.models.DoctorProfile;
import com.transcetamol.userservice.dto.DoctorSummaryResponse;
import com.transcetamol.userservice.models.enums.ConsultationMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, UUID> {
    @Query("""
        select new com.transcetamol.userservice.dto.DoctorSummaryResponse(
            u.id, u.firstName, u.lastName, s.name, u.profilePictureId)
        from DoctorProfile d
        join User u on u.id = d.userId
        left join Specialty s on s.id = d.specialtyId
        where d.userId in :doctorIds
        order by u.id
        """)
    List<DoctorSummaryResponse> findSummariesByUserIds(@Param("doctorIds") Set<UUID> doctorIds);

    Optional<DoctorProfile> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);
    boolean existsByLicenseNumber(String licenseNumber);
    boolean existsByLicenseNumberAndUserIdNot(String licenseNumber, UUID userId);
    List<DoctorProfile> findBySpecialtyId(UUID specialtyId);
    List<DoctorProfile> findByConsultationMode(ConsultationMode mode);
    List<DoctorProfile> findByYearsExperienceGreaterThanEqual(Integer years);
}
