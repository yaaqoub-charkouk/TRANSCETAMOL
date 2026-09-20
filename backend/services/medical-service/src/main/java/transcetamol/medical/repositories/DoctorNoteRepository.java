package transcetamol.medical.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import transcetamol.medical.models.DoctorNote;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DoctorNoteRepository
        extends JpaRepository<DoctorNote, UUID> {

    Optional<DoctorNote> findByConsultation_Id(UUID consultationId);
}