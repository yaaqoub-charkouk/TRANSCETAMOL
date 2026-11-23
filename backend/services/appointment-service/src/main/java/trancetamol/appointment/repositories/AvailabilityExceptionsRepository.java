package trancetamol.appointment.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import trancetamol.appointment.entity.AvailabilityExceptions;
import trancetamol.appointment.entity.WeeklyAvailability;

import java.util.List;
import java.util.UUID;

public interface AvailabilityExceptionsRepository extends JpaRepository<AvailabilityExceptions, UUID> {
    List<AvailabilityExceptions> findByDoctorId(UUID doctorId);

    void deleteByDoctorId(UUID doctorId);

}
