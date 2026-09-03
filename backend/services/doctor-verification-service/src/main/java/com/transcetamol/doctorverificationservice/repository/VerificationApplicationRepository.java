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

    Optional<VerificationApplication> findByIdAndCaseId(UUID id, UUID caseId);

    Optional<VerificationApplication> findByCaseIdAndRevisionNumber(UUID caseId, Integer revisionNumber);

    Optional<VerificationApplication> findTopByCaseIdOrderByRevisionNumberDesc(UUID caseId);

    List<VerificationApplication> findByCaseIdOrderByRevisionNumberAsc(UUID caseId);

    boolean existsByCaseIdAndRevisionNumber(UUID caseId, Integer revisionNumber);

    Page<VerificationApplication> findAllByOrderBySubmittedAtAsc(Pageable pageable);

    Page<VerificationApplication> findByStatusOrderBySubmittedAtAsc(VerificationApplicationStatus status, Pageable pageable);

    Page<VerificationApplication> findByProfessionalCategoryOrderBySubmittedAtAsc(ProfessionalCategory category, Pageable pageable);

    Page<VerificationApplication> findByStatusAndProfessionalCategoryOrderBySubmittedAtAsc(
            VerificationApplicationStatus status, ProfessionalCategory category, Pageable pageable);
}