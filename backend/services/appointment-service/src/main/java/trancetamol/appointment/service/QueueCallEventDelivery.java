package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QueueCallEventDelivery {

    private final QueueCallOutboxStore outboxStore;
    private final UserServiceClient userServiceClient;
    private final CommunicationServiceClient communicationClient;

    public enum DeliveryResult {
        ALREADY_ACKNOWLEDGED,
        ACKNOWLEDGED,
        LEASE_LOST
    }

    /*
     * The caller must run outside a database transaction.
     *
     * Patient recipients and payloads must be constructed from
     * the agreed queue/frontend contract.
     */
    public DeliveryResult deliver(
            QueueCallOutboxStore.ClaimedEvent event,
            UUID workerId,
            String serviceAccessToken,
            List<UUID> affectedPatientIds,
            Map<String, Object> secretaryData,
            Map<String, Object> patientData
    ) {
        Objects.requireNonNull(event, "Outbox event is required");
        Objects.requireNonNull(workerId, "Worker ID is required");

        if (event.batchDelivered()) {
            return DeliveryResult.ALREADY_ACKNOWLEDGED;
        }

        if (serviceAccessToken == null || serviceAccessToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Service access token is required"
            );
        }

        Objects.requireNonNull(
                secretaryData,
                "Secretary event data is required"
        );

        Objects.requireNonNull(
                patientData,
                "Patient event data is required"
        );

        /*
         * A successful call-next affects at least the called patient.
         * Reject an empty selection rather than silently omitting
         * the required patient refresh.
         */
        if (affectedPatientIds == null
                || affectedPatientIds.isEmpty()
                || affectedPatientIds.stream().anyMatch(id -> id == null)
                || !affectedPatientIds.contains(event.patientId())) {
            throw new IllegalArgumentException(
                    "Affected patients must include the called patient"
            );
        }

        List<UUID> patientIds = affectedPatientIds.stream()
                .distinct()
                .toList();

        if (!outboxStore.renewLease(event.id(), workerId)) {
            return DeliveryResult.LEASE_LOST;
        }

        /*
         * A failed lookup throws. It is never interpreted as
         * an empty secretary list.
         */
        List<UUID> secretaryIds =
                userServiceClient.getActiveSecretaryIds(
                        event.doctorId(),
                        serviceAccessToken
                );

        List<CommunicationServiceClient.RealtimeEventRequest> events =
                new ArrayList<>();

        /*
         * Communication Service rejects empty recipient lists.
         * No active secretaries is valid, so omit this event.
         */
        if (!secretaryIds.isEmpty()) {
            events.add(
                    new CommunicationServiceClient.RealtimeEventRequest(
                            QueueCallEventIds.secretaryAction(
                                    event.batchEventId()
                            ),
                            secretaryIds,
                            CommunicationServiceClient
                                    .EventCategory.ACTION_REQUIRED,
                            "PATIENT_CALLED",
                            secretaryData
                    )
            );
        }

        events.add(
                new CommunicationServiceClient.RealtimeEventRequest(
                        QueueCallEventIds.patientRefresh(
                                event.batchEventId()
                        ),
                        patientIds,
                        CommunicationServiceClient
                                .EventCategory.REFRESH,
                        "QUEUE_UPDATED",
                        patientData
                )
        );

        /*
         * Check ownership again after the User Service call.
         */
        if (!outboxStore.renewLease(event.id(), workerId)) {
            return DeliveryResult.LEASE_LOST;
        }

        communicationClient.publishEvents(
                events,
                serviceAccessToken
        );

        /*
         * Acknowledges HTTP batch acceptance, not WebSocket receipt.
         */
        boolean acknowledged = outboxStore.acknowledgeBatch(
                event.id(),
                workerId
        );

        return acknowledged
                ? DeliveryResult.ACKNOWLEDGED
                : DeliveryResult.LEASE_LOST;
    }
}