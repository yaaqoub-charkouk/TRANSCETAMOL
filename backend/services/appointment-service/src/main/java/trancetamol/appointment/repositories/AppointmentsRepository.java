package trancetamol.appointment.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import trancetamol.appointment.entity.Appointments;

import java.util.UUID;

public interface AppointmentsRepository extends JpaRepository<Appointments, UUID> {
}
