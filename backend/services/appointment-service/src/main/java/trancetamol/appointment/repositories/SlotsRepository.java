package trancetamol.appointment.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import trancetamol.appointment.entity.Slots;
import trancetamol.appointment.enums.SlotStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SlotsRepository extends JpaRepository<Slots, UUID> {

    List<Slots> findByDoctorIdAndStartTimeGreaterThanEqualAndStartTimeLessThan(
            UUID doctorId,
            Instant from,
            Instant to
    );

    List<Slots> findByDoctorIdOrderByStartTimeAsc(UUID doctorId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Slots s WHERE s.id = :slotId")
    Optional<Slots> findByIdForUpdate(@Param("slotId") UUID slotId);


    @Query("""
    SELECT s FROM Slots s
    WHERE s.doctorId = :doctorId
      AND s.status = :status
      AND s.startTime >= :from
      AND s.startTime < :to
      AND s.startTime > :now
    ORDER BY s.startTime ASC
    """)
    List<Slots> findAvailableSlots(
            @Param("doctorId") UUID doctorId,
            @Param("status") SlotStatus status,
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("now") Instant now
    );
}
