package com.transcetamol.doctorverificationservice.service;

import com.transcetamol.doctorverificationservice.models.VerificationAuditEvent;
import com.transcetamol.doctorverificationservice.models.enums.ChangeActorType;
import com.transcetamol.doctorverificationservice.repository.VerificationAuditEventRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class VerificationAuditService {

    private final VerificationAuditEventRepository auditRepository;

    public VerificationAuditService(VerificationAuditEventRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    public void record(UUID caseId, UUID applicationId, String action,
                       ChangeActorType actorType, UUID actorUserId,
                       String reason, String metadata, UUID correlationId) {
        VerificationAuditEvent event = new VerificationAuditEvent();
        event.setCaseId(caseId);
        event.setApplicationId(applicationId);
        event.setAction(action);
        event.setActorType(actorType);
        event.setActorUserId(actorUserId);
        event.setReason(reason);
        event.setMetadata(metadata);
        event.setCorrelationId(correlationId);
        auditRepository.save(event);
    }
}