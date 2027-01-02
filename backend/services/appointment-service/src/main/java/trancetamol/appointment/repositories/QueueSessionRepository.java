package trancetamol.appointment.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import trancetamol.appointment.entity.QueueSession;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface QueueSessionRepository
        extends JpaRepository<QueueSession, UUID> {

    Optional<QueueSession> findByDoctorIdAndSessionDate(
            UUID doctorId,
            LocalDate sessionDate
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT q FROM QueueSession q
        WHERE q.id = :id
    """)
    Optional<QueueSession> findByIdForUpdate(
            @Param("id") UUID id
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT q FROM QueueSession q
        WHERE q.doctorId = :doctorId
          AND q.sessionDate = :date
    """)
    Optional<QueueSession> findByDoctorAndDateForUpdate(
            @Param("doctorId") UUID doctorId,
            @Param("date") LocalDate date
    );

    @Modifying
    @Query(value = """
    INSERT INTO queue_sessions (
        id,
        doctor_id,
        session_date,
        status,
        next_position,
        version,
        created_at,
        update_at
    )
    VALUES (
        :id,
        :doctorId,
        :date,
        'OPEN',
        1,
        0,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    )
    ON CONFLICT (doctor_id, session_date)
    DO NOTHING
    """, nativeQuery = true)
    int createIfAbsent(
            @Param("id") UUID id,
            @Param("doctorId") UUID doctorId,
            @Param("date") LocalDate date
    );
}