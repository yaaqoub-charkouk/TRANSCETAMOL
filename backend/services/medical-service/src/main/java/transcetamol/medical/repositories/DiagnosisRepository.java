package transcetamol.medical.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import transcetamol.medical.models.Diagnosis;

import java.util.Optional;
import java.util.UUID;

public interface DiagnosisRepository
        extends JpaRepository<Diagnosis, UUID> {


    Optional<Diagnosis> findByIdAndConsultation_Id(
            UUID diagnosisId,
            UUID consultationId
    );

}
