package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.models.DoctorSecretary;
import com.transcetamol.userservice.models.DoctorSecretaryId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DoctorSecretaryRepository extends JpaRepository<DoctorSecretary, DoctorSecretaryId> {
    List<DoctorSecretary> findByDoctorId(UUID doctorId);
    List<DoctorSecretary> findBySecretaryId(UUID secretaryId);
    Optional<DoctorSecretary> findByDoctorIdAndSecretaryId(UUID doctorId, UUID secretaryId);
    boolean existsByDoctorIdAndSecretaryId(UUID doctorId, UUID secretaryId);
}
