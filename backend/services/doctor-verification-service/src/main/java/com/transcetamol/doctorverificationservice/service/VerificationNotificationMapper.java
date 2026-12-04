package com.transcetamol.doctorverificationservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.transcetamol.doctorverificationservice.models.OutboxEvent;
import com.transcetamol.doctorverificationservice.models.enums.OutboxEventType;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class VerificationNotificationMapper {
    private final ObjectMapper objectMapper;

    public VerificationNotificationMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> snapshot(OutboxEventType type, Map<String, Object> payload) {
        UUID recipientId = UUID.fromString(String.valueOf(payload.get("doctorUserId")));
        return Map.of("recipientId", recipientId.toString(), "type", type.name(), "title", title(type));
    }

    public Map<String, Object> request(OutboxEvent event) {
        try {
            JsonNode payload = objectMapper.readTree(event.getPayload());
            if (payload == null || !payload.isObject()) {
                throw new IllegalArgumentException("Invalid notification outbox payload");
            }
            JsonNode notification = payload.get("notification");
            String recipientId;
            String title;
            if (notification != null) {
                recipientId = notification.path("recipientId").asText();
                title = notification.path("title").asText();
                if (!event.getEventType().name().equals(notification.path("type").asText())) {
                    throw new IllegalArgumentException("Notification type does not match its outbox event");
                }
            } else {
                recipientId = payload.path("doctorUserId").asText();
                title = title(event.getEventType());
            }
            if (title.isBlank() || title.length() > 255) {
                throw new IllegalArgumentException("Invalid notification title");
            }
            return Map.of("eventId", event.getId().toString(),
                    "recipientId", UUID.fromString(recipientId).toString(),
                    "type", event.getEventType().name(), "title", title);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid notification outbox payload");
        }
    }

    private String title(OutboxEventType type) {
        return switch (type) {
            case VERIFICATION_APPLICATION_SUBMITTED -> "Your doctor verification application has been submitted.";
            case VERIFICATION_CHANGES_REQUESTED -> "Changes are required to your doctor verification application.";
            case DOCTOR_VERIFICATION_APPROVED -> "Your doctor verification has been approved.";
            case DOCTOR_VERIFICATION_REJECTED -> "Your doctor verification application has been rejected.";
            case DOCTOR_VERIFICATION_SUSPENDED -> "Your doctor verification has been suspended.";
            case DOCTOR_VERIFICATION_REINSTATED -> "Your doctor verification has been reinstated.";
            case DOCTOR_VERIFICATION_REVOKED -> "Your doctor verification has been revoked.";
            case DOCTOR_ACCESS_CHANGE_REQUESTED -> throw new IllegalArgumentException("Access changes belong to Auth Service");
        };
    }
}
