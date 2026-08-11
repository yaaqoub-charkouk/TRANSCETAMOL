package transcetamol.medical.repositories;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import transcetamol.medical.enums.TreatmentStatus;
import transcetamol.medical.models.Consultation;
import transcetamol.medical.models.Treatment;

import java.util.List;
import java.util.UUID;


public interface TreatmentRepository extends JpaRepository<UUID, Treatment> {

    Page<Treatment> findByMedicalFolderPatientId(
            UUID patientId,
            Pageable pageable
    );

    List<Treatment> findTop3ByMedicalFolderPatientIdAndStatusOrderByStartDateDesc(
            UUID patientId,
            TreatmentStatus status
    );

}
