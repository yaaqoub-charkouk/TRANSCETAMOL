package com.transcetamol.doctorverificationservice.repository;

import com.transcetamol.doctorverificationservice.models.OutboxEvent;
import com.transcetamol.doctorverificationservice.models.enums.OutboxEventStatus;
import com.transcetamol.doctorverificationservice.models.enums.OutboxEventType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

    @Query("""
            SELECT e FROM OutboxEvent e
            WHERE e.status IN :statuses
              AND (e.status = com.transcetamol.doctorverificationservice.models.enums.OutboxEventStatus.PENDING
                   OR e.nextRetryAt IS NOT NULL)
              AND (e.nextRetryAt IS NULL OR e.nextRetryAt <= :now)
            ORDER BY e.createdAt ASC
            """)
    List<OutboxEvent> findDueEvents(@Param("statuses") Collection<OutboxEventStatus> statuses,
                                    @Param("now") Instant now, Pageable pageable);

    Optional<OutboxEvent> findTopByAggregateIdAndEventTypeOrderByCreatedAtDescIdDesc(
            UUID aggregateId, OutboxEventType eventType);

    List<OutboxEvent> findByAggregateIdAndStatusInOrderByCreatedAtAsc(
            UUID aggregateId, Collection<OutboxEventStatus> statuses);
}
