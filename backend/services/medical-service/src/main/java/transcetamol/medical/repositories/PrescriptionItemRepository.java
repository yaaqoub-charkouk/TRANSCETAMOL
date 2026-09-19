package transcetamol.medical.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import transcetamol.medical.models.PrescriptionItem;

import java.util.UUID;

public interface PrescriptionItemRepository
        extends JpaRepository<PrescriptionItem, UUID> {

}
