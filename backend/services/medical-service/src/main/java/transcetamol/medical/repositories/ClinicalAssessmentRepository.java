package transcetamol.medical.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import transcetamol.medical.models.ClinicalAssessment;

import java.util.Optional;
import java.util.UUID;


@Repository
public interface ClinicalAssessmentRepository
        extends JpaRepository<ClinicalAssessment, UUID> {

    Optional<ClinicalAssessment> findByConsultation_Id(UUID consultationId);

    boolean existsByConsultation_Id(UUID consultationId);
}
