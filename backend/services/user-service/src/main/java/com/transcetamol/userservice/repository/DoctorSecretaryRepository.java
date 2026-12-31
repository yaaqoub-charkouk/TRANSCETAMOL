package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.models.DoctorSecretary;
import com.transcetamol.userservice.models.DoctorSecretaryId;
import com.transcetamol.userservice.dto.SecretaryWorkspaceDoctor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DoctorSecretaryRepository extends JpaRepository<DoctorSecretary, DoctorSecretaryId> {
    @Query("select ds.secretaryId from DoctorSecretary ds where ds.doctorId = :doctorId and ds.status = ACTIVE order by ds.secretaryId")
    List<UUID> findActiveSecretaryIds(@Param("doctorId") UUID doctorId);

    List<DoctorSecretary> findByDoctorId(UUID doctorId);
    List<DoctorSecretary> findBySecretaryId(UUID secretaryId);
    @Query("""
            select new com.transcetamol.userservice.dto.SecretaryWorkspaceDoctor(
                u.id, u.firstName, u.lastName, s.name, u.profilePictureId)
            from DoctorSecretary ds
            join User u on u.id = ds.doctorId
            join DoctorProfile dp on dp.userId = ds.doctorId
            left join Specialty s on s.id = dp.specialtyId
            where ds.secretaryId = :secretaryId and ds.status = ACTIVE
            order by u.lastName, u.firstName, u.id
            """)
    List<SecretaryWorkspaceDoctor> findActiveWorkspaceDoctors(@Param("secretaryId") UUID secretaryId);
    Optional<DoctorSecretary> findByDoctorIdAndSecretaryId(UUID doctorId, UUID secretaryId);
    boolean existsByDoctorIdAndSecretaryId(UUID doctorId, UUID secretaryId);
}
