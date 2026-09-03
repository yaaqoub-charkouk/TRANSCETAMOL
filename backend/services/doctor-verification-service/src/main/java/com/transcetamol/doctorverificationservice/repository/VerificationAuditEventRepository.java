package com.transcetamol.doctorverificationservice.repository;

import com.transcetamol.doctorverificationservice.models.VerificationAuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VerificationAuditEventRepository extends JpaRepository<VerificationAuditEvent, UUID> {

    List<VerificationAuditEvent> findByCaseIdOrderByCreatedAtDesc(UUID caseId);

    List<VerificationAuditEvent> findByApplicationIdOrderByCreatedAtDesc(UUID applicationId);
}