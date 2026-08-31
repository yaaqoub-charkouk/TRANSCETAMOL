package com.transcetamol.doctorverificationservice.repository;

import com.transcetamol.doctorverificationservice.models.VerificationDocument;
import com.transcetamol.doctorverificationservice.models.enums.DocumentReviewStatus;
import com.transcetamol.doctorverificationservice.models.enums.VerificationDocumentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VerificationDocumentRepository extends JpaRepository<VerificationDocument, UUID> {

    List<VerificationDocument> findByApplicationIdOrderByCreatedAtAsc(UUID applicationId);

    Optional<VerificationDocument> findByIdAndApplicationId(UUID id, UUID applicationId);

    boolean existsByApplicationIdAndFileId(UUID applicationId, UUID fileId);

    long countByApplicationId(UUID applicationId);

    void deleteByIdAndApplicationId(UUID id, UUID applicationId);

    boolean existsByApplicationIdAndDocumentTypeAndReviewStatus(
            UUID applicationId, VerificationDocumentType documentType, DocumentReviewStatus reviewStatus);
}