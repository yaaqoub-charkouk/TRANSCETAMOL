package trancetamol.appointment.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import trancetamol.appointment.entity.QueueEntry;
import trancetamol.appointment.enums.QueueEntryStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QueueEntryRepository
        extends JpaRepository<QueueEntry, UUID> {

    Optional<QueueEntry> findByAppointmentId(UUID appointmentId);

    List<QueueEntry> findBySessionIdOrderByPositionAsc(UUID sessionId);

    Optional<QueueEntry>
    findFirstBySessionIdAndStatusOrderByPositionAsc(
            UUID sessionId,
            QueueEntryStatus status
    );

    boolean existsBySessionIdAndStatus(
            UUID sessionId,
            QueueEntryStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT e FROM QueueEntry e
    WHERE e.id = :id
""")
    Optional<QueueEntry> findByIdForUpdate(
            @Param("id") UUID id
    );

    //keep??
    boolean existsByAppointmentId(UUID appointmentId);

    List<QueueEntry> findByPatientId(UUID patientId);
}