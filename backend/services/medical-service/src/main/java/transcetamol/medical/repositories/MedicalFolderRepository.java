package transcetamol.medical.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import transcetamol.medical.models.MedicalFolder;

import java.util.Optional;
import java.util.UUID;




public interface MedicalFolderRepository
        extends JpaRepository<MedicalFolder, UUID> {

    Optional<MedicalFolder> findByPatientId(UUID patientId);
}