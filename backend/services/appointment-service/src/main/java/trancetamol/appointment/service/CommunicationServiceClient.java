package trancetamol.appointment.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Component
public class CommunicationServiceClient {

    private final RestClient restClient;
    private final String producerId;

    public CommunicationServiceClient(
            @Value("${services.communication.url}")
            String baseUrl,

            @Value("${services.communication.producer-id:appointment_service}")
            String producerId
    ) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();

        JdkClientHttpRequestFactory requestFactory =
                new JdkClientHttpRequestFactory(httpClient);

        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();

        this.producerId = requireText(
                producerId,
                "Notification producer ID"
        );
    }

    public enum EventCategory {
        REFRESH,
        ACTION_REQUIRED
    }

    public enum NotificationTargetType {
        APPOINTMENT,
        APPOINTMENT_REQUEST,
        QUEUE_ENTRY,
        PRESCRIPTION,
        MEDICAL_REPORT,
        VACCINATION
    }

    public record RealtimeEventRequest(
            UUID eventId,
            List<UUID> recipientIds,
            EventCategory category,
            String type,
            Map<String, Object> data
    ) {}

    public record EventBatchRequest(
            List<RealtimeEventRequest> events
    ) {}

    public record BatchResult(
            int acceptedEvents
    ) {}

    public record NotificationTarget(
            NotificationTargetType type,
            UUID id
    ) {}

    public record CreateNotificationRequest(
            UUID eventId,
            UUID recipientId,
            String type,
            String title,
            NotificationTarget target
    ) {}

    public record NotificationItem(
            UUID notificationId,
            String type,
            String title,
            Instant createdAt,
            Instant readAt,
            NotificationTarget target
    ) {}

    /*
     * A successful result means Communication Service accepted
     * the batch. It does not confirm WebSocket receipt.
     */
    public BatchResult publishEvents(
            List<RealtimeEventRequest> events,
            String serviceAccessToken
    ) {
        requireText(serviceAccessToken, "Service access token");

        if (events == null || events.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one event is required"
            );
        }

        for (RealtimeEventRequest event : events) {
            validateEvent(event);
        }

        EventBatchRequest request =
                new EventBatchRequest(List.copyOf(events));

        var response = restClient.post()
                .uri("/internal/events/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .headers(headers ->
                        headers.setBearerAuth(serviceAccessToken)
                )
                .body(request)
                .retrieve()
                .toEntity(BatchResult.class);

        BatchResult result = response.getBody();

        if (response.getStatusCode().value() != 202
                || result == null
                || result.acceptedEvents() != request.events().size()) {
            throw new IllegalStateException(
                    "Communication Service did not acknowledge the full event batch"
            );
        }

        return result;
    }

    /*
     * Both 201 (new notification) and 200 (identical replay)
     * are successful acknowledgements.
     *
     * HTTP errors, including a 409 content conflict, propagate
     * to the caller. They must not mark the outbox as delivered.
     */
    public NotificationItem createNotification(
            CreateNotificationRequest request,
            String serviceAccessToken
    ) {
        requireText(serviceAccessToken, "Service access token");
        validateNotification(request);

        var response = restClient.post()
                .uri("/internal/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Notification-Producer", producerId)
                .headers(headers ->
                        headers.setBearerAuth(serviceAccessToken)
                )
                .body(request)
                .retrieve()
                .toEntity(NotificationItem.class);

        int status = response.getStatusCode().value();
        NotificationItem result = response.getBody();

        if ((status != 200 && status != 201)
                || result == null
                || result.notificationId() == null
                || result.createdAt() == null
                || !Objects.equals(result.type(), request.type())
                || !Objects.equals(result.title(), request.title())
                || !Objects.equals(result.target(), request.target())) {
            throw new IllegalStateException(
                    "Communication Service returned an invalid notification acknowledgement"
            );
        }

        return result;
    }

    private static void validateEvent(
            RealtimeEventRequest event
    ) {
        Objects.requireNonNull(event, "Event is required");
        Objects.requireNonNull(event.eventId(), "Event ID is required");
        Objects.requireNonNull(event.category(), "Event category is required");
        Objects.requireNonNull(event.data(), "Event data is required");

        requireText(event.type(), "Event type");

        if (event.recipientIds() == null
                || event.recipientIds().isEmpty()
                || event.recipientIds().stream().anyMatch(id -> id == null)) {
            throw new IllegalArgumentException(
                    "Event recipients must be a nonempty list of UUIDs"
            );
        }
    }

    private static void validateNotification(
            CreateNotificationRequest request
    ) {
        Objects.requireNonNull(request, "Notification is required");
        Objects.requireNonNull(request.eventId(), "Event ID is required");
        Objects.requireNonNull(request.recipientId(), "Recipient ID is required");

        String type = requireText(request.type(), "Notification type");
        String title = requireText(request.title(), "Notification title");

        if (type.length() > 100
                || !type.matches("[A-Z][A-Z0-9_]*")) {
            throw new IllegalArgumentException(
                    "Invalid notification type"
            );
        }

        if (title.length() > 255) {
            throw new IllegalArgumentException(
                    "Notification title must not exceed 255 characters"
            );
        }

        if (request.target() != null) {
            Objects.requireNonNull(
                    request.target().type(),
                    "Target type is required"
            );
            Objects.requireNonNull(
                    request.target().id(),
                    "Target ID is required"
            );
        }
    }

    private static String requireText(
            String value,
            String field
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    field + " is required"
            );
        }

        return value;
    }
}