package com.transcetamol.doctorverificationservice.repository;

import com.transcetamol.doctorverificationservice.models.VerificationStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VerificationStatusHistoryRepository extends JpaRepository<VerificationStatusHistory, UUID> {

    List<VerificationStatusHistory> findByDoctorVerificationIdOrderByCreatedAtDesc(UUID doctorVerificationId);
}