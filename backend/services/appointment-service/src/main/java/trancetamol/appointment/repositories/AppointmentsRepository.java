package trancetamol.appointment.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import trancetamol.appointment.entity.Appointments;
import trancetamol.appointment.enums.AppointmentStatus;

import org.springframework.data.domain.Pageable;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentsRepository extends JpaRepository<Appointments, UUID> {


    boolean existsBySlotIdAndStatus(UUID slotId, AppointmentStatus status
    );

    //ADTODO: NEEDED??
    List<Appointments> findByDoctorIdAndStatus(
            UUID doctorId,
            AppointmentStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Appointments a WHERE a.id = :appointmentId")
    Optional<Appointments> findByIdForUpdate(@Param("appointmentId")
                                             UUID appointmentId);

    List<Appointments> findByPatientId(UUID patientId);

    List<Appointments> findByDoctorId(UUID doctorId);

    long countByPatientIdAndStatusAndStartTimeAfter(
            UUID patientId,
            AppointmentStatus status,
            Instant now
    );


    //ADTODO: what is  Pageable
    List<Appointments>
    findByPatientIdAndStatusAndStartTimeAfterOrderByStartTimeAsc(
            UUID patientId,
            AppointmentStatus status,
            Instant now,
            Pageable pageable
    );

    @Query("""
    SELECT a
    FROM Appointments a
    WHERE a.status = :status
      AND a.endTime < :cutoff
      AND NOT EXISTS (
          SELECT e.id
          FROM QueueEntry e
          WHERE e.appointmentId = a.id
      )
    ORDER BY a.endTime ASC
    """)
    List<Appointments> findUnattendedAppointments(
            @Param("status") AppointmentStatus status,
            @Param("cutoff") Instant cutoff,
            Pageable pageable
    );

}
