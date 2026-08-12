package transcetamol.medical.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import transcetamol.medical.models.Prescription;

import java.util.UUID;


public interface PrescriptionRepository extends JpaRepository<UUID, Prescription> {

    Page<Prescription> findByConsultationMedicalFolderPatientId(
            UUID patientId,
            Pageable pageable
    );
}
