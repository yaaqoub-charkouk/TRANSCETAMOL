
package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trancetamol.appointment.entity.CareAccessOutbox;
import trancetamol.appointment.repositories.CareAccessOutboxRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CareAccessOutboxStore {

    private final CareAccessOutboxRepository repository;

    @Transactional
    public List<CareAccessOutbox> claimBatch(UUID workerId) {
        Instant now = Instant.now();

        List<UUID> ids = repository.claimableIds(now, 20);

        List<CareAccessOutbox> events =
                repository.findAllById(ids);

        Instant leaseExpiry = now.plusSeconds(120);

        for (CareAccessOutbox event : events) {
            event.claim(workerId, leaseExpiry);
        }

        repository.flush();

        return events;
    }

    @Transactional
    public void acknowledge(UUID eventId, UUID workerId) {
        repository.findById(eventId).ifPresent(event -> {
            if (event.ownedBy(workerId)) {
                event.markDelivered();
            }
        });
    }

    @Transactional
    public void fail(UUID eventId, UUID workerId) {
        repository.findById(eventId).ifPresent(event -> {
            if (event.ownedBy(workerId)) {
                event.recordFailure();
            }
        });
    }
}
