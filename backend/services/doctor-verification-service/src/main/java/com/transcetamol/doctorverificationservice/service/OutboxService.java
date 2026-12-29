package com.transcetamol.doctorverificationservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.transcetamol.doctorverificationservice.models.DoctorVerification;
import com.transcetamol.doctorverificationservice.models.OutboxEvent;
import com.transcetamol.doctorverificationservice.models.enums.DoctorAccessSyncStatus;
import com.transcetamol.doctorverificationservice.models.enums.OutboxEventStatus;
import com.transcetamol.doctorverificationservice.models.enums.OutboxEventType;
import com.transcetamol.doctorverificationservice.repository.DoctorVerificationRepository;
import com.transcetamol.doctorverificationservice.repository.OutboxEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class OutboxService {

    private final OutboxEventRepository outboxEventRepository;
    private final DoctorVerificationRepository doctorVerificationRepository;
    private final ObjectMapper objectMapper;
    private final VerificationNotificationMapper notificationMapper;

    public OutboxService(OutboxEventRepository outboxEventRepository,
                         DoctorVerificationRepository doctorVerificationRepository,
                         ObjectMapper objectMapper,
                         VerificationNotificationMapper notificationMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.doctorVerificationRepository = doctorVerificationRepository;
        this.objectMapper = objectMapper;
        this.notificationMapper = notificationMapper;
    }

    public OutboxEvent enqueue(UUID aggregateId, String aggregateType, OutboxEventType eventType,
                               Map<String, Object> payload) {
        OutboxEvent event = new OutboxEvent();
        event.setAggregateId(aggregateId);
        event.setAggregateType(aggregateType);
        event.setEventType(eventType);
        event.setStatus(OutboxEventStatus.PENDING);
        event.setAttempts(0);
        var storedPayload = new HashMap<>(payload);
        if (eventType != OutboxEventType.DOCTOR_ACCESS_CHANGE_REQUESTED) {
            storedPayload.put("notification", notificationMapper.snapshot(eventType, payload));
        }
        event.setPayload(toJson(storedPayload));
        return outboxEventRepository.save(event);
    }

    /**
     * Marks the last pending/failed DOCTOR_ACCESS_CHANGE_REQUESTED for a doctor as due
     * for an immediate retry; creates a fresh event if none is in flight.
     */
    public void retryDoctorAccessSync(UUID doctorUserId) {
        DoctorVerification dv = doctorVerificationRepository.findByDoctorUserId(doctorUserId).orElse(null);
        if (dv == null) {
            log.warn("Retry access sync requested for unknown doctor {}", doctorUserId);
            return;
        }
        OutboxEvent pending = outboxEventRepository
                .findTopByAggregateIdAndEventTypeOrderByCreatedAtDescIdDesc(
                        doctorUserId, OutboxEventType.DOCTOR_ACCESS_CHANGE_REQUESTED)
                .orElse(null);
        if (pending != null && pending.getStatus() != OutboxEventStatus.PUBLISHED) {
            pending.setStatus(OutboxEventStatus.PENDING);
            pending.setAttempts(0);
            pending.setNextRetryAt(Instant.now());
            outboxEventRepository.save(pending);
            log.info("Scheduled immediate retry of access-sync event {} for doctor {}", pending.getId(), doctorUserId);
            return;
        }
        if (dv.getAccessSyncStatus() == DoctorAccessSyncStatus.FAILED
                || dv.getAccessSyncStatus() == DoctorAccessSyncStatus.PENDING) {
            enqueue(doctorUserId, "DOCTOR_VERIFICATION", OutboxEventType.DOCTOR_ACCESS_CHANGE_REQUESTED,
                    Map.of(
                            "doctorUserId", doctorUserId.toString(),
                            "desiredAccess", dv.getDoctorAccessDesired(),
                            "verificationStatus", dv.getStatus().name()
                    ));
            log.info("Re-enqueued access-sync event for doctor {}", doctorUserId);
        }
    }

    private String toJson(Map<String, Object> payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize outbox payload", e);
        }
    }
}
