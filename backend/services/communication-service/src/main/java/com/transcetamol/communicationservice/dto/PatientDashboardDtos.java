package com.transcetamol.communicationservice.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class PatientDashboardDtos {
    private PatientDashboardDtos() {}

    public record Response(Notifications notifications, Messages messages) {}

    public record Notifications(long unreadCount, List<NotificationItem> items) {}

    public record Messages(long unreadMessageCount) {}

    public record NotificationItem(UUID notificationId, String type, String title,
                                   LocalDateTime createdAt, LocalDateTime readAt,
                                   NotificationDtos.Target target) {}
}
