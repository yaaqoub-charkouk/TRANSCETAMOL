package trancetamol.appointment.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import trancetamol.appointment.entity.WeeklyAvailability;

import java.util.List;
import java.util.UUID;

public interface WeeklyAvailabilityRepository extends JpaRepository<WeeklyAvailability, UUID> {

    List<WeeklyAvailability> findByDoctorId(UUID doctorId);

    void deleteByDoctorId(UUID doctorId);
}
