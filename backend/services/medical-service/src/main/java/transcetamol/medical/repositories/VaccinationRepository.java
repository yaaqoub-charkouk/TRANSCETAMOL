package transcetamol.medical.repositories;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import transcetamol.medical.models.Allergy;
import transcetamol.medical.models.Vaccination;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VaccinationRepository extends JpaRepository<Vaccination, UUID> {

    Page<Vaccination> findByMedicalFolderPatientId(
            UUID patientId,
            Pageable pageable
    );


    Optional<Vaccination>
    findFirstByMedicalFolderPatientIdAndNextDueDateGreaterThanEqualOrderByNextDueDateAsc(
            UUID patientId,
            LocalDate date
    );

}
