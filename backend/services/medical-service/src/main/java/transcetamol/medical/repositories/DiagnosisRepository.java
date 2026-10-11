package transcetamol.medical.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import transcetamol.medical.models.Diagnosis;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DiagnosisRepository
        extends JpaRepository<Diagnosis, UUID> {


    Optional<Diagnosis> findByIdAndConsultation_Id(
            UUID diagnosisId,
            UUID consultationId
    );


    boolean existsByConsultation_IdAndPrimaryTrue(UUID consultationId);

    boolean existsByConsultation_IdAndPrimaryTrueAndIdNot(
            UUID consultationId,
            UUID diagnosisId
    );

}
