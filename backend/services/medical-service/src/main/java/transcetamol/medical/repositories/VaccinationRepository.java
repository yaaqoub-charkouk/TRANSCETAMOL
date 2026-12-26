package transcetamol.medical.repositories;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import transcetamol.medical.enums.VaccinationStatus;
import transcetamol.medical.models.Vaccination;

import java.time.LocalDate;
import java.util.Optional;
import java.util.List;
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

    @Query("""
            select v from Vaccination v
            where v.medicalFolder.patientId = ?1
              and v.status in ?2
              and v.nextDueDate is not null
            order by v.nextDueDate, v.id
            """)
    List<Vaccination> findOutstandingReminders(
            UUID patientId,
            List<VaccinationStatus> statuses
    );

}
