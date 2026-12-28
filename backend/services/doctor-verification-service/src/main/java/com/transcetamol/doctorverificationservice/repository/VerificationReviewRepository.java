package com.transcetamol.doctorverificationservice.repository;

import com.transcetamol.doctorverificationservice.models.VerificationReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface VerificationReviewRepository extends JpaRepository<VerificationReview, UUID> {

    java.util.List<VerificationReview> findTop5ByOrderByReviewedAtDescIdAsc();

    Optional<VerificationReview> findByApplicationId(UUID applicationId);

    boolean existsByApplicationId(UUID applicationId);
}