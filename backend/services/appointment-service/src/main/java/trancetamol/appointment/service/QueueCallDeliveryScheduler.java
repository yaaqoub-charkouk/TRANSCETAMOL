package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "queue-call.delivery.enabled",
        havingValue = "true"
)
public class QueueCallDeliveryScheduler {

    private final QueueCallOutboxStore outboxStore;
    private final KeycloakServiceTokenClient tokenClient;
    private final QueueCallEventPlanProvider planProvider;
    private final QueueCallEventDelivery eventDelivery;
    private final QueueCallNotificationDelivery notificationDelivery;

    /*
     * Intentionally not @Transactional.
     *
     * Claiming and acknowledging use separate store transactions.
     * All outbound HTTP occurs outside those transactions.
     */
    @Scheduled(
            fixedDelayString = "${queue-call.delivery.poll-delay-ms:5000}"
    )
    public void deliverPendingEvents() {
        UUID workerId = UUID.randomUUID();

        final List<QueueCallOutboxStore.ClaimedEvent> events;

        try {
            events = outboxStore.claimBatch(workerId);
        } catch (RuntimeException ex) {
            log.error(
                    "Unable to claim queue-call outbox work; failure type={}",
                    ex.getClass().getSimpleName()
            );
            return;
        }

        if (events.isEmpty()) {
            return;
        }

        final String accessToken;

        try {
            accessToken = tokenClient.getAccessToken();
        } catch (RuntimeException ex) {
            log.warn(
                    "Unable to obtain queue-call service token; failure type={}",
                    ex.getClass().getSimpleName()
            );

            for (var event : events) {
                finishSafely(event.id(), workerId);
            }

            return;
        }

        for (var event : events) {
            deliverOne(event, workerId, accessToken);
        }
    }

    private void deliverOne(
            QueueCallOutboxStore.ClaimedEvent event,
            UUID workerId,
            String accessToken
    ) {
        try {
            if (!outboxStore.renewLease(event.id(), workerId)) {
                return;
            }

            if (!event.batchDelivered()) {
                boolean stillOwned = deliverBatch(
                        event,
                        workerId,
                        accessToken
                );

                if (!stillOwned) {
                    return;
                }
            }

            /*
             * Attempt notification delivery even if batch preparation,
             * secretary lookup, or event publishing failed.
             *
             * The two acknowledgements are independent.
             */
            if (!event.notificationDelivered()) {
                deliverNotification(
                        event,
                        workerId,
                        accessToken
                );
            }

        } catch (RuntimeException ex) {
            log.warn(
                    "Queue-call processing failed for event {}; failure type={}",
                    event.id(),
                    ex.getClass().getSimpleName()
            );

        } finally {
            finishSafely(event.id(), workerId);
        }
    }

    private boolean deliverBatch(
            QueueCallOutboxStore.ClaimedEvent event,
            UUID workerId,
            String accessToken
    ) {
        try {
            var plan = planProvider.prepare(event);

            if (plan == null) {
                throw new IllegalStateException(
                        "Queue-call event plan is missing"
                );
            }

            var result = eventDelivery.deliver(
                    event,
                    workerId,
                    accessToken,
                    plan.affectedPatientIds(),
                    plan.secretaryData(),
                    plan.patientData()
            );

            return result !=
                    QueueCallEventDelivery.DeliveryResult.LEASE_LOST;

        } catch (RuntimeException ex) {
            log.warn(
                    "Queue event batch remains pending for event {}; failure type={}",
                    event.id(),
                    ex.getClass().getSimpleName()
            );

            /*
             * Notification delivery performs its own lease check.
             * A batch failure must not prevent an independent attempt.
             */
            return true;
        }
    }

    private void deliverNotification(
            QueueCallOutboxStore.ClaimedEvent event,
            UUID workerId,
            String accessToken
    ) {
        try {
            notificationDelivery.deliver(
                    event,
                    workerId,
                    accessToken
            );

        } catch (RuntimeException ex) {
            log.warn(
                    "Queue notification remains pending for event {}; failure type={}",
                    event.id(),
                    ex.getClass().getSimpleName()
            );
        }
    }

    private void finishSafely(
            UUID eventId,
            UUID workerId
    ) {
        try {
            outboxStore.finishAttempt(eventId, workerId);

        } catch (RuntimeException ex) {
            /*
             * If finalization fails, the lease eventually expires.
             * The durable row remains eligible for a later retry.
             */
            log.warn(
                    "Unable to finalize queue-call attempt {}; failure type={}",
                    eventId,
                    ex.getClass().getSimpleName()
            );
        }
    }
}