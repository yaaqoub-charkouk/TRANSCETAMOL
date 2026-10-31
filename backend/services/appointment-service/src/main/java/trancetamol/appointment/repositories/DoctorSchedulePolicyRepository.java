package trancetamol.appointment.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import trancetamol.appointment.entity.AvailabilityExceptions;
import trancetamol.appointment.entity.DoctorSchedulePolicy;

import java.util.List;
import java.util.UUID;

public interface DoctorSchedulePolicyRepository extends JpaRepository<DoctorSchedulePolicy, UUID> {
    List<DoctorSchedulePolicy> findByDoctorId(UUID doctorId);
}
