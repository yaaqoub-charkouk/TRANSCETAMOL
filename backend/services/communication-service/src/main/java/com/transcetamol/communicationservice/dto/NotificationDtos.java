package com.transcetamol.communicationservice.dto;

import com.transcetamol.communicationservice.models.Notification;
import com.transcetamol.communicationservice.models.NotificationTargetType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class NotificationDtos {
    private NotificationDtos() {}

    public record Target(@NotNull NotificationTargetType type, @NotNull UUID id) {}
    public record CreateRequest(@NotNull UUID eventId, @NotNull UUID recipientId,
            @NotBlank @Size(max = 100) @Pattern(regexp = "[A-Z][A-Z0-9_]*") String type,
            @NotBlank @Size(max = 255) String title, @Valid Target target) {}
    public record InboxPage(List<Item> items, int page, int size, long totalElements, int totalPages) {}
    public record ReadResponse(UUID notificationId, Instant readAt) {}
    public record Item(UUID notificationId, String type, String title, Instant createdAt,
                       Instant readAt, Target target) {
        public static Item from(Notification n) {
            return new Item(n.getNotificationId(), n.getType(), n.getTitle(), n.getCreatedAt(), n.getReadAt(),
                    n.getTargetType() == null ? null : new Target(n.getTargetType(), n.getTargetId()));
        }
    }
}
