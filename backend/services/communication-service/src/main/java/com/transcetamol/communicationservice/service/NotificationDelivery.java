package com.transcetamol.communicationservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class NotificationDelivery {
    private final PrivateDelivery delivery;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deliver(NotificationCreationService.NotificationCreated event) {
        delivery.send(event.recipientId(), "/queue/notifications", event.notification());
    }
}
