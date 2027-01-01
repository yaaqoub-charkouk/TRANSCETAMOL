package transcetamol.medical.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import transcetamol.medical.enums.ConsultationStatus;
import transcetamol.medical.models.Consultation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import transcetamol.medical.enums.ConsultationMode;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConsultationRepository
        extends JpaRepository<Consultation, UUID> {


    @Query("SELECT DISTINCT c.medicalFolder.patientId FROM Consultation c WHERE c.doctorId = :doctorId")
    List<UUID> findPatientIdsByDoctorId(UUID doctorId);

    @Query("""
            SELECT c.id AS id, c.medicalFolder.patientId AS patientId,
                   c.status AS status, c.mode AS mode, c.startedAt AS startedAt, c.closedAt AS closedAt
            FROM Consultation c
            WHERE c.doctorId = :doctorId
              AND c.status = COALESCE(:status, c.status)
              AND c.mode = COALESCE(:mode, c.mode)
              AND (CAST(:fromDate AS LocalDateTime) IS NULL OR c.startedAt >= :fromDate)
              AND (CAST(:toDate AS LocalDateTime) IS NULL OR c.startedAt < :toDate)
              AND (:searching = false OR c.medicalFolder.patientId IN :patientIds)
            """)
    Page<DoctorVisit> findDoctorConsultations(
            UUID doctorId,
            ConsultationStatus status,
            ConsultationMode mode,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            boolean searching,
            List<UUID> patientIds,
            Pageable pageable
    );

    interface DoctorVisit {
        UUID getId();
        UUID getPatientId();
        ConsultationStatus getStatus();
        ConsultationMode getMode();
        LocalDateTime getStartedAt();
        LocalDateTime getClosedAt();
    }

    @Query("""
            SELECT c FROM Consultation c
            WHERE c.medicalFolder.patientId = :patientId
              AND (c.status = CLOSED OR c.doctorId = :doctorId)
              AND c.status = COALESCE(:status, c.status)
            """)
    Page<Consultation> findVisibleConsultations(
            UUID patientId,
            UUID doctorId,
            ConsultationStatus status,
            Pageable pageable
    );

    boolean existsByMedicalFolder_IdAndStatus(
            UUID medicalFolderId,
            ConsultationStatus status
    );
}
