package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import trancetamol.appointment.entity.QueueEntry;
import trancetamol.appointment.enums.QueueEntryStatus;
import trancetamol.appointment.repositories.QueueEntryRepository;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DefaultQueueCallEventPlanProvider
        implements QueueCallEventPlanProvider {

    private static final Set<QueueEntryStatus> REFRESH_STATUSES =
            Set.of(
                    QueueEntryStatus.WAITING,
                    QueueEntryStatus.CALLED,
                    QueueEntryStatus.START_PENDING,
                    QueueEntryStatus.IN_CONSULTATION,
                    QueueEntryStatus.DEFERRED
            );

    private final QueueEntryRepository queueEntryRepository;

    @Override
    @Transactional(readOnly = true)
    public EventPlan prepare(
            QueueCallOutboxStore.ClaimedEvent event
    ) {
        Objects.requireNonNull(event, "Outbox event is required");

        List<QueueEntry> entries = queueEntryRepository
                .findBySessionIdOrderByPositionAsc(event.sessionId());

        Set<UUID> patientIds = new LinkedHashSet<>();

        for (QueueEntry entry : entries) {
            if (REFRESH_STATUSES.contains(entry.getStatus())) {
                UUID patientId = Objects.requireNonNull(
                        entry.getPatientId(),
                        "Queue entry patient ID is missing"
                );

                patientIds.add(patientId);
            }
        }

        /*
         * Always include the patient associated with this call.
         * Their queue status may have changed before delivery
         * or before a retry.
         */
        patientIds.add(
                Objects.requireNonNull(
                        event.patientId(),
                        "Called patient ID is missing"
                )
        );

        Map<String, Object> secretaryData = Map.of(
                "sessionId", event.sessionId().toString(),
                "queueEntryId", event.entryId().toString(),
                "calledAt", event.calledAt().toString()
        );

        /*
         * Other patients receive a refresh signal without the
         * called patient's ID or queue-entry ID.
         *
         * updatedAt represents the original call time, not the
         * retry time or a timestamp of the current queue snapshot.
         */
        Map<String, Object> patientData = Map.of(
                "sessionId", event.sessionId().toString(),
                "updatedAt", event.calledAt().toString()
        );

        return new EventPlan(
                List.copyOf(patientIds),
                secretaryData,
                patientData
        );
    }
}