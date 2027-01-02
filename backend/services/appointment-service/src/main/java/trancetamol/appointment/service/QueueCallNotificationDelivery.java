package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QueueCallNotificationDelivery {

    /*
     * Keep this content unchanged for retries of existing events.
     * Communication Service returns 409 if the same event ID and
     * recipient are retried with different notification content.
     */
    private static final String NOTIFICATION_TYPE = "YOUR_TURN";
    private static final String NOTIFICATION_TITLE = "It is your turn";

    private final QueueCallOutboxStore outboxStore;
    private final CommunicationServiceClient communicationClient;

    public enum DeliveryResult {
        ALREADY_ACKNOWLEDGED,
        ACKNOWLEDGED,
        LEASE_LOST
    }

    /*
     * Intentionally not @Transactional.
     *
     * The store methods use short, separate database transactions.
     * The HTTP request runs after lease renewal has committed.
     *
     * The caller must also run outside a database transaction.
     */
    public DeliveryResult deliver(
            QueueCallOutboxStore.ClaimedEvent event,
            UUID workerId,
            String serviceAccessToken
    ) {
        Objects.requireNonNull(event, "Outbox event is required");
        Objects.requireNonNull(workerId, "Worker ID is required");

        if (event.notificationDelivered()) {
            return DeliveryResult.ALREADY_ACKNOWLEDGED;
        }

        if (serviceAccessToken == null || serviceAccessToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Service access token is required"
            );
        }

        /*
         * Do not send if another worker owns the event or our
         * lease has already expired.
         */
        if (!outboxStore.renewLease(event.id(), workerId)) {
            return DeliveryResult.LEASE_LOST;
        }

        var target =
                new CommunicationServiceClient.NotificationTarget(
                        CommunicationServiceClient
                                .NotificationTargetType.QUEUE_ENTRY,
                        event.entryId()
                );

        var request =
                new CommunicationServiceClient.CreateNotificationRequest(
                        event.notificationEventId(),
                        event.patientId(),
                        NOTIFICATION_TYPE,
                        NOTIFICATION_TITLE,
                        target
                );

        /*
         * The client accepts both:
         * 201: newly persisted notification
         * 200: identical notification already exists
         *
         * HTTP errors propagate without acknowledging delivery.
         */
        communicationClient.createNotification(
                request,
                serviceAccessToken
        );

        boolean acknowledged =
                outboxStore.acknowledgeNotification(
                        event.id(),
                        workerId
                );

        return acknowledged
                ? DeliveryResult.ACKNOWLEDGED
                : DeliveryResult.LEASE_LOST;
    }
}