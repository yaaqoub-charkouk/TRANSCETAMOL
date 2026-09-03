package com.transcetamol.doctorverificationservice.repository;

import com.transcetamol.doctorverificationservice.models.OutboxEvent;
import com.transcetamol.doctorverificationservice.models.enums.OutboxEventStatus;
import com.transcetamol.doctorverificationservice.models.enums.OutboxEventType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

    List<OutboxEvent> findTop20ByStatusInAndNextRetryAtIsNullOrNextRetryAtLessThanEqualOrderByCreatedAtAsc(
            Collection<OutboxEventStatus> statuses, Instant now);

    Optional<OutboxEvent> findTopByAggregateIdAndEventTypeOrderByCreatedAtDesc(
            UUID aggregateId, OutboxEventType eventType);

    List<OutboxEvent> findByAggregateIdAndStatusInOrderByCreatedAtAsc(
            UUID aggregateId, Collection<OutboxEventStatus> statuses);
}