package com.transcetamol.communicationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class MessageDelivery {
    private final SimpMessagingTemplate messaging;

    // A saved row is not final until commit. Rolled-back messages must never reach clients.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deliver(MessageService.MessageCommitted event) {
        for (var recipient : event.recipients()) {
            try {
                messaging.convertAndSendToUser(recipient.toString(), "/queue/messages", event.message());
            } catch (RuntimeException e) {
                // The committed message stays recoverable through REST history. Do not log message content.
                log.warn("Live delivery failed for message {}; history remains available", event.message().id());
            }
        }
    }
}
