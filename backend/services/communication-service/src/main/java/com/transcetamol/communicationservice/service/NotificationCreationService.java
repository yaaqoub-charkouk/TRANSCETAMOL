package com.transcetamol.communicationservice.service;

import com.transcetamol.communicationservice.dto.NotificationDtos.*;
import com.transcetamol.communicationservice.exception.NotificationException;
import com.transcetamol.communicationservice.models.Notification;
import com.transcetamol.communicationservice.repository.NotificationRepository;
import com.transcetamol.communicationservice.security.NotificationProducerGuard;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.validation.annotation.Validated;
import java.util.Objects;
import java.util.UUID;

@Service
@Validated
public class NotificationCreationService {
    private final NotificationRepository notifications;
    private final NotificationProducerGuard producers;
    private final TransactionTemplate transaction;
    private final ApplicationEventPublisher events;

    public NotificationCreationService(NotificationRepository notifications, NotificationProducerGuard producers,
                                       PlatformTransactionManager manager, ApplicationEventPublisher events) {
        this.notifications = notifications;
        this.producers = producers;
        this.events = events;
        this.transaction = new TransactionTemplate(manager);
        this.transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public record Result(Item notification, boolean created) {}
    public record NotificationCreated(UUID recipientId, Item notification) {}

    public Result create(String producerId, @NotNull @Valid CreateRequest request) {
        String producer = producers.requireProducer(producerId, request.type());
        try {
            return transaction.execute(status -> {
                var existing = notifications.findByProducerIdAndEventIdAndRecipientId(
                        producer, request.eventId(), request.recipientId());
                if (existing.isPresent()) return replay(existing.get(), request);
                var target = request.target();
                var notification = new Notification(request.recipientId(), producer, request.eventId(),
                        request.type(), request.title(), target == null ? null : target.type(), target == null ? null : target.id());
                notifications.saveAndFlush(notification);
                var item = Item.from(notification);
                events.publishEvent(new NotificationCreated(notification.getRecipientId(), item));
                return new Result(item, true);
            });
        } catch (DataIntegrityViolationException failure) {
            // A competing insert may win. Read only after the failed transaction has rolled back.
            return transaction.execute(status -> notifications.findByProducerIdAndEventIdAndRecipientId(
                            producer, request.eventId(), request.recipientId())
                    .map(existing -> replay(existing, request)).orElseThrow(() -> failure));
        }
    }

    private Result replay(Notification existing, CreateRequest request) {
        var target = request.target();
        if (!existing.getType().equals(request.type()) || !existing.getTitle().equals(request.title())
                || !Objects.equals(existing.getTargetType(), target == null ? null : target.type())
                || !Objects.equals(existing.getTargetId(), target == null ? null : target.id())) {
            throw new NotificationException(HttpStatus.CONFLICT, "NOTIFICATION_EVENT_CONFLICT",
                    "This event and recipient already exist with different notification content");
        }
        return new Result(Item.from(existing), false);
    }
}
