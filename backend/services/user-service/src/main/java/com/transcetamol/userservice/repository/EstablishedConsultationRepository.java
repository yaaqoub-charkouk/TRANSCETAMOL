package com.transcetamol.userservice.repository;
import com.transcetamol.userservice.models.EstablishedConsultation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface EstablishedConsultationRepository extends JpaRepository<EstablishedConsultation, UUID> {
}
