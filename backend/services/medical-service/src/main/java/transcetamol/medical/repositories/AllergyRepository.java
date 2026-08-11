package transcetamol.medical.repositories;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import transcetamol.medical.models.Allergy;

import java.util.UUID;




public interface AllergyRepository extends JpaRepository<UUID, Allergy> {

    Page<Allergy> findByMedicalFolderPatientId(
            UUID patientId,
            Pageable pageable
    );

}
