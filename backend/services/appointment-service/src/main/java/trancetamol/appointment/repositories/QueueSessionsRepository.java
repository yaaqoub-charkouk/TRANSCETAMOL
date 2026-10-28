package trancetamol.appointment.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import trancetamol.appointment.entity.QueueSessions;

import java.util.UUID;

public interface QueueSessionsRepository extends JpaRepository<QueueSessions, UUID> {
}
