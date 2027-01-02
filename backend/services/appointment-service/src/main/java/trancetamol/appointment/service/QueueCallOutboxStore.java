package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import trancetamol.appointment.entity.QueueCallOutbox;
import trancetamol.appointment.repositories.QueueCallOutboxRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QueueCallOutboxStore {

    private static final int BATCH_SIZE = 20;

    private static final Duration LEASE_DURATION =
            Duration.ofSeconds(120);

    private final QueueCallOutboxRepository repository;

    /*
     * Return immutable snapshots rather than managed entities.
     * HTTP clients do not need access to persistence state.
     */
    public record ClaimedEvent(
            UUID id,
            UUID batchEventId,
            UUID notificationEventId,
            UUID sessionId,
            UUID entryId,
            UUID appointmentId,
            UUID doctorId,
            UUID patientId,
            Instant calledAt,
            boolean batchDelivered,
            boolean notificationDelivered
    ) {
        private static ClaimedEvent from(QueueCallOutbox event) {
            return new ClaimedEvent(
                    event.getId(),
                    event.getBatchEventId(),
                    event.getNotificationEventId(),
                    event.getSessionId(),
                    event.getEntryId(),
                    event.getAppointmentId(),
                    event.getDoctorId(),
                    event.getPatientId(),
                    event.getCalledAt(),
                    event.isBatchDelivered(),
                    event.isNotificationDelivered()
            );
        }
    }

    @Transactional
    public List<ClaimedEvent> claimBatch(UUID workerId) {
        Objects.requireNonNull(workerId, "Worker ID is required");

        Instant now = Instant.now();

        List<QueueCallOutbox> events =
                repository.findClaimableForUpdate(now, BATCH_SIZE);

        Instant leaseExpiry = now.plus(LEASE_DURATION);

        for (QueueCallOutbox event : events) {
            event.claim(workerId, leaseExpiry);
        }

        repository.flush();

        return events.stream()
                .map(ClaimedEvent::from)
                .toList();
    }

    /*
     * Call before processing each event and before another outbound
     * operation if processing has taken significant time.
     *
     * An expired owner cannot reclaim its lease through this method.
     */
    @Transactional
    public boolean renewLease(UUID eventId, UUID workerId) {
        Optional<QueueCallOutbox> owned =
                findOwnedForUpdate(eventId, workerId);

        if (owned.isEmpty()) {
            return false;
        }

        QueueCallOutbox event = owned.get();

        if (event.fullyDelivered()) {
            return false;
        }

        event.renewLease(Instant.now().plus(LEASE_DURATION));
        return true;
    }

    @Transactional
    public boolean acknowledgeBatch(
            UUID eventId,
            UUID workerId
    ) {
        Optional<QueueCallOutbox> owned =
                findOwnedForUpdate(eventId, workerId);

        if (owned.isEmpty()) {
            return false;
        }

        owned.get().markBatchDelivered();
        return true;
    }

    @Transactional
    public boolean acknowledgeNotification(
            UUID eventId,
            UUID workerId
    ) {
        Optional<QueueCallOutbox> owned =
                findOwnedForUpdate(eventId, workerId);

        if (owned.isEmpty()) {
            return false;
        }

        owned.get().markNotificationDelivered();
        return true;
    }

    /*
     * Call after attempting the two delivery branches.
     *
     * Fully acknowledged work releases its lease.
     * Any remaining work receives exponential retry backoff.
     */
    @Transactional
    public boolean finishAttempt(
            UUID eventId,
            UUID workerId
    ) {
        Optional<QueueCallOutbox> owned =
                findOwnedForUpdate(eventId, workerId);

        if (owned.isEmpty()) {
            return false;
        }

        QueueCallOutbox event = owned.get();

        if (event.fullyDelivered()) {
            event.releaseLease();
        } else {
            event.recordFailure(Instant.now());
        }

        return true;
    }

    private Optional<QueueCallOutbox> findOwnedForUpdate(
            UUID eventId,
            UUID workerId
    ) {
        Objects.requireNonNull(eventId, "Event ID is required");
        Objects.requireNonNull(workerId, "Worker ID is required");

        /*
         * Check time after obtaining the lock, since acquiring it
         * may have waited for another transaction.
         */
        return repository.findByIdForUpdate(eventId)
                .filter(event ->
                        event.ownedBy(workerId, Instant.now())
                );
    }
}