package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.models.ResponsiblePatient;
import com.transcetamol.userservice.models.ResponsiblePatientId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ResponsiblePatientRepository extends JpaRepository<ResponsiblePatient, ResponsiblePatientId> {
    List<ResponsiblePatient> findByResponsibleId(UUID responsibleId);
    List<ResponsiblePatient> findByPatientId(UUID patientId);
    Optional<ResponsiblePatient> findByResponsibleIdAndPatientId(UUID responsibleId, UUID patientId);
    boolean existsByResponsibleIdAndPatientId(UUID responsibleId, UUID patientId);
}
