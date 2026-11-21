package transcetamol.medical.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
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


    Page<Consultation> findByMedicalFolderPatientId(
            UUID patientId,
            Pageable pageable
    ); // the method to get all consultations that their medicalfolder.patientId == patientId;


    Optional<Consultation> findFirstByMedicalFolderPatientIdOrderByStartedAtDesc(
            UUID patientId
    );

    boolean existsByMedicalFolder_IdAndStatus(
            UUID medicalFolderId,
            ConsultationStatus status
    );
    Page<Consultation> findByMedicalFolderPatientIdAndStatus(
            UUID patientId,
            ConsultationStatus status,
            Pageable pageable
    );
}
