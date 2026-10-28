package trancetamol.appointment.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import trancetamol.appointment.entity.Slots;

import java.util.UUID;

public interface SlotsRepository extends JpaRepository<Slots, UUID> {
}
