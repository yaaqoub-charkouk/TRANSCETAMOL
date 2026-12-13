package com.transcetamol.userservice.repository;
import com.transcetamol.userservice.models.AppointmentCareGrant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface AppointmentCareGrantRepository extends JpaRepository<AppointmentCareGrant, UUID> {
    boolean existsByDoctorIdAndPatientIdAndGrantsAccessTrue(UUID doctorId, UUID patientId);
}
