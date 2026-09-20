package transcetamol.medical.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import transcetamol.medical.models.MedicalReport;
import transcetamol.medical.models.Vaccination;

import java.util.UUID;


@Repository
public interface MedicalReportRepository extends JpaRepository<MedicalReport, UUID> {

    Page<MedicalReport> findByMedicalFolderPatientId(
            UUID patientId,
            Pageable pageable
    );


}
