package transcetamol.medical.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import transcetamol.medical.models.PrescriptionItem;

import java.util.Optional;
import java.util.UUID;


@Repository
public interface PrescriptionItemRepository
        extends JpaRepository<PrescriptionItem, UUID> {

    Optional<PrescriptionItem> findByIdAndPrescription_Id(
            UUID itemId,
            UUID prescriptionId
    );

    boolean existsByPrescription_Id(UUID prescriptionId);
}
