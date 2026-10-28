package trancetamol.appointment.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import trancetamol.appointment.entity.DoctorSchedulePolicy;

import java.util.UUID;

public interface DoctorSchedulePolicyRepository extends JpaRepository<DoctorSchedulePolicy, UUID> {
}
