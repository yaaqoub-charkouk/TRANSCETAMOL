package transcetamol.medical.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import transcetamol.medical.models.MedicalFolder;

import java.util.Optional;
import java.util.UUID;



@Repository
public interface MedicalFolderRepository
        extends JpaRepository<MedicalFolder, UUID> {

    Optional<MedicalFolder> findByPatientId(UUID patientId);
}