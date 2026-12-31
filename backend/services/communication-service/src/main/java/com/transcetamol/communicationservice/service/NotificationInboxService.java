package com.transcetamol.communicationservice.service;

import com.transcetamol.communicationservice.dto.NotificationDtos.InboxPage;
import com.transcetamol.communicationservice.dto.NotificationDtos.Item;
import com.transcetamol.communicationservice.dto.NotificationDtos.ReadResponse;
import com.transcetamol.communicationservice.exception.NotificationException;
import com.transcetamol.communicationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationInboxService {
    private final NotificationRepository notifications;

    @Transactional(readOnly = true)
    public InboxPage list(UUID recipientId, int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new NotificationException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST",
                    "Page must be non-negative, size must be between 1 and 100, and the offset must fit in an integer");
        }
        var result = notifications.findByRecipientIdOrderByCreatedAtDescNotificationIdDesc(
                recipientId, PageRequest.of(page, size));
        return new InboxPage(result.getContent().stream().map(Item::from).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional
    public ReadResponse markRead(UUID recipientId, UUID notificationId) {
        notifications.markReadIfUnread(notificationId, recipientId, Instant.now().truncatedTo(ChronoUnit.MICROS));
        var notification = notifications.findByNotificationIdAndRecipientId(notificationId, recipientId)
                .orElseThrow(() -> new NotificationException(HttpStatus.NOT_FOUND, "NOTIFICATION_NOT_FOUND",
                        "Notification not found"));
        return new ReadResponse(notification.getNotificationId(), notification.getReadAt());
    }
}
