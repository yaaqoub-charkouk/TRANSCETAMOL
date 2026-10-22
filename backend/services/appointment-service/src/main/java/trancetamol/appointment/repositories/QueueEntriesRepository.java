package trancetamol.appointment.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import trancetamol.appointment.entity.QueueEntries;

import java.util.UUID;

public interface QueueEntriesRepository extends JpaRepository<QueueEntries, UUID> {
}
