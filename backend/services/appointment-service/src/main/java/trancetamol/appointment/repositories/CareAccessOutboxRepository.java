package trancetamol.appointment.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import trancetamol.appointment.entity.CareAccessOutbox;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface CareAccessOutboxRepository
        extends JpaRepository<CareAccessOutbox, UUID> {

    @Query(value = """
            SELECT id
            FROM care_access_outbox
            WHERE delivered = false
              AND next_attempt_at <= :now
              AND (lease_until IS NULL OR lease_until < :now)
            ORDER BY created_at, appointment_version
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<UUID> claimableIds(
            @Param("now") Instant now,
            @Param("batchSize") int batchSize
    );
}