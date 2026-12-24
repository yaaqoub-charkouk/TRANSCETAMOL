package com.transcetamol.communicationservice.controller;

import com.transcetamol.communicationservice.security.NotificationProducerGuard;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import com.transcetamol.communicationservice.service.PrivateDelivery;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequiredArgsConstructor
@Slf4j
public class InternalEventController {
    private final PrivateDelivery delivery;
    private final NotificationProducerGuard producers;

    public enum EventCategory { REFRESH, ACTION_REQUIRED }
    public record EventBatchRequest(@NotEmpty List<@NotNull @Valid RealtimeEventRequest> events) {}
    public record RealtimeEventRequest(@NotNull UUID eventId, @NotEmpty List<@NotNull UUID> recipientIds,
            @NotNull EventCategory category, @NotBlank String type, @NotNull Map<String, Object> data) {}
    public record DeliveredEvent(UUID eventId, EventCategory category, String type, Map<String, Object> data) {}
    public record BatchResult(int acceptedEvents) {}

    @PostMapping("/internal/events/batch")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public BatchResult accept(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody EventBatchRequest request) {
        producers.authenticatedProducer(jwt);
        for (var event : request.events()) {
            var payload = new DeliveredEvent(event.eventId(), event.category(), event.type(), event.data());
            for (var recipient : new LinkedHashSet<>(event.recipientIds())) {
                try {
                    delivery.send(recipient, "/queue/events", payload);
                } catch (RuntimeException failure) {
                    log.warn("Event delivery failed for event {}", event.eventId());
                }
            }
        }
        return new BatchResult(request.events().size());
    }
}
