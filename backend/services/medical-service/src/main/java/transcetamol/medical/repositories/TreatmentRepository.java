package transcetamol.medical.repositories;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import transcetamol.medical.enums.TreatmentStatus;
import transcetamol.medical.models.Consultation;
import transcetamol.medical.models.Treatment;

import java.util.List;
import java.util.UUID;

@Repository
public interface TreatmentRepository extends JpaRepository<Treatment, UUID> {

    Page<Treatment> findByMedicalFolderPatientId(
            UUID patientId,
            Pageable pageable
    );

    List<Treatment> findTop3ByMedicalFolderPatientIdAndStatusOrderByStartDateDesc(
            UUID patientId,
            TreatmentStatus status
    );

    long countByMedicalFolderPatientIdAndStatus(
            UUID patientId,
            TreatmentStatus status
    );

    Page<Treatment> findByMedicalFolderPatientIdAndStatus(
            UUID patientId,
            TreatmentStatus status,
            Pageable pageable
    );
}
