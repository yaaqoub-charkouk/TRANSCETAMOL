package transcetamol.medical.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import transcetamol.medical.enums.PrescriptionStatus;
import transcetamol.medical.models.Prescription;

import java.util.Optional;
import java.util.UUID;


@Repository
public interface PrescriptionRepository
        extends JpaRepository<Prescription, UUID> {

    @Query("""
            SELECT p FROM Prescription p
            JOIN p.consultation c
            WHERE c.medicalFolder.patientId = :patientId
              AND ((c.status = CLOSED AND p.status <> DRAFT) OR c.doctorId = :doctorId)
            """)
    Page<Prescription> findVisiblePrescriptions(
            UUID patientId,
            UUID doctorId,
            Pageable pageable
    );

    boolean existsByConsultation_Id(UUID consultationId);


    Optional<Prescription> findByConsultation_Id(UUID consultationId);

    boolean existsByConsultation_IdAndStatus(
            UUID consultationId,
            PrescriptionStatus status
    );
}
