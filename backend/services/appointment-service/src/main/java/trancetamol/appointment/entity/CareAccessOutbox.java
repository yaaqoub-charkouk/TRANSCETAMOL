
package trancetamol.appointment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor
@Table(
        name = "care_access_outbox",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_care_access_appointment_version",
                columnNames = {"appointment_id", "appointment_version"}
        ),
        indexes = @Index(
                name = "idx_care_access_pending",
                columnList = "delivered, next_attempt_at"
        )
)
public class CareAccessOutbox {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "appointment_id", nullable = false)
    private UUID appointmentId;

    @Column(name = "doctor_id", nullable = false)
    private UUID doctorId;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Column(name = "grants_access", nullable = false)
    private boolean grantsAccess;

    @Column(name = "appointment_version", nullable = false)
    private int appointmentVersion;

    @Column(nullable = false)
    private boolean delivered = false;

    @Column(nullable = false)
    private int attempts = 0;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "lease_until")
    private Instant leaseUntil;

    @Column(name = "lease_owner")
    private UUID leaseOwner;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    public CareAccessOutbox(
            Appointments appointment,
            boolean grantsAccess
    ) {
        this.appointmentId = appointment.getId();
        this.doctorId = appointment.getDoctorId();
        this.patientId = appointment.getPatientId();
        this.appointmentVersion = appointment.getVersion();
        this.grantsAccess = grantsAccess;

        this.createdAt = Instant.now();
        this.nextAttemptAt = createdAt;
    }

    public void claim(UUID workerId, Instant leaseExpiry) {
        this.leaseOwner = workerId;
        this.leaseUntil = leaseExpiry;
    }

    public boolean ownedBy(UUID workerId) {
        return !delivered && workerId.equals(leaseOwner);
    }

    public void markDelivered() {
        this.delivered = true;
        this.deliveredAt = Instant.now();
        this.leaseOwner = null;
        this.leaseUntil = null;
    }

    public void recordFailure() {
        this.attempts++;

        long delay = Math.min(
                300,
                5L * (1L << Math.min(attempts - 1, 6))
        );

        this.nextAttemptAt = Instant.now().plusSeconds(delay);
        this.leaseOwner = null;
        this.leaseUntil = null;
    }
}
