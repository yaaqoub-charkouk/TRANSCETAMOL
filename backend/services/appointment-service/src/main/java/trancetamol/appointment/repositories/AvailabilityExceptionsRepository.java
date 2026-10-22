package trancetamol.appointment.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import trancetamol.appointment.entity.AvailabilityExceptions;

import java.util.UUID;

public interface AvailabilityExceptionsRepository extends JpaRepository<AvailabilityExceptions, UUID> {
}
