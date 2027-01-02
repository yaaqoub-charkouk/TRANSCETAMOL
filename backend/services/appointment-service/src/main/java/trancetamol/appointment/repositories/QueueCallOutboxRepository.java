package trancetamol.appointment.repositories;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import trancetamol.appointment.entity.QueueCallOutbox;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QueueCallOutboxRepository
        extends JpaRepository<QueueCallOutbox, UUID> {

    /*
     * This query must run inside the claiming transaction.
     *
     * SKIP LOCKED allows another worker to claim different rows
     * without waiting for this worker's locks.
     */
    @Query(value = """
            SELECT *
            FROM queue_call_outbox
            WHERE (
                batch_delivered = false
                OR notification_delivered = false
            )
              AND (
                next_attempt_at IS NULL
                OR next_attempt_at <= :now
              )
              AND (
                lease_until IS NULL
                OR lease_until <= :now
              )
            ORDER BY created_at, id
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<QueueCallOutbox> findClaimableForUpdate(
            @Param("now") Instant now,
            @Param("batchSize") int batchSize
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT event
            FROM QueueCallOutbox event
            WHERE event.id = :id
            """)
    Optional<QueueCallOutbox> findByIdForUpdate(
            @Param("id") UUID id
    );

    // Retained for compatibility; workers must use the claiming query.
    List<QueueCallOutbox>
    findTop50ByBatchDeliveredFalseOrNotificationDeliveredFalseOrderByCreatedAtAsc();
}