package trancetamol.appointment.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import trancetamol.appointment.entity.AppointmentRequestEntity;
import trancetamol.appointment.enums.AppointmentRequestStatus;

//import java.awt.print.Pageable;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentRequestRepository
        extends JpaRepository<AppointmentRequestEntity, UUID> {

    List<AppointmentRequestEntity> findByDoctorIdAndStatusInOrderByExpiresAtAsc(
            UUID doctorId,
            Collection<AppointmentRequestStatus> statuses
    );

    long countByPatientIdAndStatusIn(
            UUID patientId,
            Collection<AppointmentRequestStatus> statuses
    );

    List<AppointmentRequestEntity>
    findByPatientIdAndStatusInOrderByExpiresAtAsc(
            UUID patientId,
            Collection<AppointmentRequestStatus> statuses,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT r
    FROM AppointmentRequestEntity r
    WHERE r.id = :id
    """)
    Optional<AppointmentRequestEntity> findByIdForUpdate(
            @Param("id") UUID id
    );

    boolean existsByOriginalAppointmentIdAndStatusIn(
            UUID originalAppointmentId,
            Collection<AppointmentRequestStatus> statuses
    );

    List<AppointmentRequestEntity>
    findTop50ByStatusAndExpiresAtBeforeOrderByExpiresAtAsc(
            AppointmentRequestStatus status,
            Instant now
    );
}