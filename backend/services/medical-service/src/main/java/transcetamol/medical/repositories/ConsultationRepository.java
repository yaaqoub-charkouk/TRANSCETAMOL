package transcetamol.medical.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import transcetamol.medical.enums.ConsultationStatus;
import transcetamol.medical.models.Consultation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConsultationRepository
        extends JpaRepository<Consultation, UUID> {


    @Query("""
            SELECT c FROM Consultation c
            WHERE c.medicalFolder.patientId = :patientId
              AND (c.status = CLOSED OR c.doctorId = :doctorId)
              AND c.status = COALESCE(:status, c.status)
            """)
    Page<Consultation> findVisibleConsultations(
            UUID patientId,
            UUID doctorId,
            ConsultationStatus status,
            Pageable pageable
    );

    boolean existsByMedicalFolder_IdAndStatus(
            UUID medicalFolderId,
            ConsultationStatus status
    );
}
