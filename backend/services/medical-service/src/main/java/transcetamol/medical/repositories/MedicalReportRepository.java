package transcetamol.medical.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import transcetamol.medical.models.MedicalReport;
import transcetamol.medical.models.Vaccination;

import java.util.UUID;



public interface MedicalReportRepository extends JpaRepository<UUID, MedicalReport> {

    Page<MedicalReport> findByMedicalFolderPatientId(
            UUID patientId,
            Pageable pageable
    );


}
