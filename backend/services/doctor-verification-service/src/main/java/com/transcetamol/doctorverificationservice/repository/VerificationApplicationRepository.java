package com.transcetamol.doctorverificationservice.repository;

import com.transcetamol.doctorverificationservice.models.VerificationApplication;
import com.transcetamol.doctorverificationservice.models.enums.ProfessionalCategory;
import com.transcetamol.doctorverificationservice.models.enums.VerificationApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VerificationApplicationRepository extends JpaRepository<VerificationApplication, UUID> {

    interface StatusCount {
        VerificationApplicationStatus getStatus();
        long getTotal();
    }

    @org.springframework.data.jpa.repository.Query("""
            select a.status as status, count(a) as total from VerificationApplication a group by a.status
            """)
    List<StatusCount> countByApplicationStatus();

    List<VerificationApplication> findTop5ByStatusOrderBySubmittedAtAscIdAsc(VerificationApplicationStatus status);

    Optional<VerificationApplication> findByIdAndCaseId(UUID id, UUID caseId);

    Optional<VerificationApplication> findByCaseIdAndRevisionNumber(UUID caseId, Integer revisionNumber);

    Optional<VerificationApplication> findTopByCaseIdOrderByRevisionNumberDesc(UUID caseId);

    List<VerificationApplication> findByCaseIdOrderByRevisionNumberAsc(UUID caseId);

    boolean existsByCaseIdAndRevisionNumber(UUID caseId, Integer revisionNumber);

    Page<VerificationApplication> findByStatus(VerificationApplicationStatus status, Pageable pageable);

    Page<VerificationApplication> findByProfessionalCategory(ProfessionalCategory category, Pageable pageable);

    Page<VerificationApplication> findByStatusAndProfessionalCategory(
            VerificationApplicationStatus status, ProfessionalCategory category, Pageable pageable);
}