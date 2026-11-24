package trancetamol.appointment.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import trancetamol.appointment.entity.Appointments;
import trancetamol.appointment.enums.AppointmentStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentsRepository extends JpaRepository<Appointments, UUID> {


    boolean existsBySlotIdAndStatusIn(UUID slotId,
            Collection<AppointmentStatus> statuses
    );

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
}
