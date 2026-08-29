package transcetamol.medical.repositories;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import transcetamol.medical.enums.AllergyClinicalStatus;
import transcetamol.medical.models.Allergy;

import java.util.List;
import java.util.UUID;




public interface AllergyRepository extends JpaRepository<Allergy, UUID> {

    Page<Allergy> findByMedicalFolderPatientId(
            UUID patientId,
            Pageable pageable
    );


    List<Allergy> findTop3ByMedicalFolderPatientIdAndClinicalStatusOrderByDiscoveredAtDesc(
            UUID patientId,
            AllergyClinicalStatus clinicalStatus
    );

}
