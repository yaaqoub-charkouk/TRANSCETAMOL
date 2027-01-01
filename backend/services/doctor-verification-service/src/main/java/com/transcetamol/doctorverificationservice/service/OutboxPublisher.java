package com.transcetamol.doctorverificationservice.service;

import com.transcetamol.doctorverificationservice.client.FileServiceTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.transcetamol.doctorverificationservice.config.OutboxProperties;
import com.transcetamol.doctorverificationservice.config.ServiceIntegrationProperties;
import com.transcetamol.doctorverificationservice.models.DoctorVerification;
import com.transcetamol.doctorverificationservice.models.OutboxEvent;
import com.transcetamol.doctorverificationservice.models.enums.DoctorAccessSyncStatus;
import com.transcetamol.doctorverificationservice.models.enums.OutboxEventStatus;
import com.transcetamol.doctorverificationservice.models.enums.OutboxEventType;
import com.transcetamol.doctorverificationservice.repository.DoctorVerificationRepository;
import com.transcetamol.doctorverificationservice.repository.OutboxEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;

@Slf4j
@Component
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final DoctorVerificationRepository doctorVerificationRepository;
    private final ServiceIntegrationProperties integrationProperties;
    private final OutboxProperties outboxProperties;
    private final VerificationNotificationMapper notificationMapper;
    private final ObjectMapper objectMapper;
    private final FileServiceTokenProvider tokens;
    private final RestClient outboundRestClient;
    private final TransactionTemplate transactionTemplate;

    public OutboxPublisher(OutboxEventRepository outboxEventRepository,
                           DoctorVerificationRepository doctorVerificationRepository,
                           ServiceIntegrationProperties integrationProperties,
                           OutboxProperties outboxProperties,
                           VerificationNotificationMapper notificationMapper,
                           @Qualifier("outboundRestClient") RestClient outboundRestClient,
                           FileServiceTokenProvider tokens,
                           ObjectMapper objectMapper,
                           PlatformTransactionManager transactionManager) {
        this.outboxEventRepository = outboxEventRepository;
        this.doctorVerificationRepository = doctorVerificationRepository;
        this.integrationProperties = integrationProperties;
        this.outboxProperties = outboxProperties;
        this.tokens = tokens;
        this.objectMapper = objectMapper;
        this.notificationMapper = notificationMapper;
        this.outboundRestClient = outboundRestClient;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms}",
            initialDelayString = "${app.outbox.poll-interval-ms}")
    public void poll() {
        List<OutboxEvent> due = outboxEventRepository
                .findDueEvents(List.of(OutboxEventStatus.PENDING, OutboxEventStatus.FAILED),
                        Instant.now(), PageRequest.of(0, 20));
        if (due.isEmpty()) {
            return;
        }
        log.info("Outbox poll: {} event(s) due", due.size());
        for (OutboxEvent dueEvent : due) {
            OutboxEvent event = markProcessing(dueEvent.getId());
            if (event == null) {
                continue;
            }
            DeliveryResult result = deliver(event);
            settle(event.getId(), event.getEventType(), result);
        }
    }

    /**
     * Immediately delivers a single event synchronously (used by an explicit retry trigger).
     */
    public boolean deliverNow(UUID eventId) {
        OutboxEvent event = outboxEventRepository.findById(eventId).orElse(null);
        if (event == null) {
            return false;
        }
        DeliveryResult result = deliver(event);
        if (result == DeliveryResult.SUCCESS) {
            settle(event.getId(), event.getEventType(), result);
            return true;
        }
        settle(event.getId(), event.getEventType(), result);
        return false;
    }

    private OutboxEvent markProcessing(UUID eventId) {
        return transactionTemplate.execute(status -> {
            OutboxEvent event = outboxEventRepository.findById(eventId).orElse(null);
            if (event == null
                    || event.getStatus() == OutboxEventStatus.PUBLISHED
                    || event.getStatus() == OutboxEventStatus.PROCESSING) {
                return null;
            }
            event.setStatus(OutboxEventStatus.PROCESSING);
            event.setAttempts(event.getAttempts() + 1);
            return outboxEventRepository.save(event);
        });
    }

    private void settle(UUID eventId, OutboxEventType eventType, DeliveryResult result) {
        transactionTemplate.executeWithoutResult(status -> {
            OutboxEvent event = outboxEventRepository.findById(eventId).orElse(null);
            if (event == null || event.getStatus() == OutboxEventStatus.PUBLISHED) {
                return;
            }
            if (result == DeliveryResult.SUCCESS) {
                event.setStatus(OutboxEventStatus.PUBLISHED);
                event.setPublishedAt(Instant.now());
                event.setNextRetryAt(null);
            } else {
                event.setStatus(OutboxEventStatus.FAILED);
                if (result == DeliveryResult.PERMANENT || event.getAttempts() >= outboxProperties.getMaxAttempts()) {
                    event.setNextRetryAt(null);
                } else {
                    event.setNextRetryAt(Instant.now().plus(backoff(event.getAttempts())));
                }
            }
            if (eventType == OutboxEventType.DOCTOR_ACCESS_CHANGE_REQUESTED && event.getNextRetryAt() == null) {
                updateAccessStatus(event, result == DeliveryResult.SUCCESS
                        ? DoctorAccessSyncStatus.SYNCED : DoctorAccessSyncStatus.FAILED);
            }
            outboxEventRepository.save(event);
        });
    }

    private void updateAccessStatus(OutboxEvent event, DoctorAccessSyncStatus status) {
        UUID doctorUserId = event.getAggregateId();
        var latest = outboxEventRepository.findTopByAggregateIdAndEventTypeOrderByCreatedAtDescIdDesc(
                doctorUserId, event.getEventType());
        if (latest.isEmpty() || !event.getId().equals(latest.get().getId())) {
            return;
        }
        DoctorVerification dv = doctorVerificationRepository.findByDoctorUserId(doctorUserId).orElse(null);
        if (dv == null) {
            log.warn("Access-sync result for unknown doctor {}", doctorUserId);
            return;
        }
        dv.setAccessSyncStatus(status);
        doctorVerificationRepository.save(dv);
    }

    private DeliveryResult deliver(OutboxEvent event) {
        String endpoint = routingEndpoint(event.getEventType());
        if (endpoint == null || endpoint.isBlank()) {
            log.warn("No delivery endpoint configured for {}; marking partly unpublished", event.getEventType());
            return DeliveryResult.PERMANENT;
        }
        boolean notification = event.getEventType() != OutboxEventType.DOCTOR_ACCESS_CHANGE_REQUESTED;
        try {
            Map<String, Object> body = buildBody(event);
            var request = (notification ? outboundRestClient.post() : outboundRestClient.put())
                    .uri(notification ? endpoint : endpoint.replaceAll("/+$", "") + "/" + event.getAggregateId())
                    .header("Content-Type", "application/json")
                    .header("Idempotency-Key", event.getId().toString());
            if (notification) {
                request.headers(headers -> headers.setBearerAuth(tokens.accessToken()));
                request.header("X-Notification-Producer", integrationProperties.getNotificationProducerId());
            }
            if (!notification) {
                var response = request.body(body).retrieve().toEntity(DoctorAccessResponse.class);
                var result = response.getBody();
                boolean confirmed = response.getStatusCode().is2xxSuccessful() && result != null
                        && Boolean.TRUE.equals(result.success())
                        && event.getAggregateId().equals(result.userId())
                        && body.get("desiredAccess").equals(result.desiredAccess());
                if (!confirmed) {
                    log.warn("Doctor access update was not confirmed for event {}", event.getId());
                    return DeliveryResult.RETRYABLE;
                }
                return DeliveryResult.SUCCESS;
            }
            HttpStatusCode status = request.body(body)
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();
            if (notification && status.value() != 200 && status.value() != 201) {
                return DeliveryResult.RETRYABLE;
            }
            log.info("Delivered outbox event {} -> {} ({})", event.getId(), event.getEventType(), status.value());
            return DeliveryResult.SUCCESS;
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 429 || e.getStatusCode().value() == 408) {
                return DeliveryResult.RETRYABLE;
            }
            log.warn("Outbox event {} permanently rejected by {}: {}", event.getId(), endpoint, e.getStatusCode().value());
            return DeliveryResult.PERMANENT;
        } catch (HttpServerErrorException | ResourceAccessException e) {
            log.warn("Outbox event {} temporarily failed ({})",
                    event.getId(), e.getClass().getSimpleName());
            return DeliveryResult.RETRYABLE;
        } catch (IllegalArgumentException e) {
            log.warn("Outbox event {} has an invalid delivery payload or configuration", event.getId());
            return DeliveryResult.PERMANENT;
        } catch (Exception e) {
            log.warn("Outbox event {} delivery error ({})", event.getId(), e.getClass().getSimpleName());
            return DeliveryResult.RETRYABLE;
        }
    }

    private String routingEndpoint(OutboxEventType eventType) {
        if (eventType == OutboxEventType.DOCTOR_ACCESS_CHANGE_REQUESTED) {
            return integrationProperties.getAuthAccessEndpoint();
        }
        return integrationProperties.getCommunicationEventsEndpoint();
    }

    private Map<String, Object> buildBody(OutboxEvent event) {
        if (event.getEventType() != OutboxEventType.DOCTOR_ACCESS_CHANGE_REQUESTED) {
            return notificationMapper.request(event);
        }
        try {
            var desiredAccess = objectMapper.readTree(event.getPayload()).get("desiredAccess");
            if (desiredAccess == null || !desiredAccess.isBoolean()) {
                throw new IllegalArgumentException("Access event must contain a boolean desiredAccess");
            }
            return Map.of("desiredAccess", desiredAccess.booleanValue());
        } catch (com.fasterxml.jackson.core.JsonProcessingException ex) {
            throw new IllegalArgumentException("Invalid access event payload", ex);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record DoctorAccessResponse(Boolean success, UUID userId, Boolean desiredAccess) {}

    private Duration backoff(int attempts) {
        long seconds = Math.min(3600L, 15L * (1L << Math.min(attempts - 1, 8)));
        return Duration.ofSeconds(Math.max(15L, seconds));
    }

    private enum DeliveryResult {
        SUCCESS,
        RETRYABLE,
        PERMANENT
    }
}
