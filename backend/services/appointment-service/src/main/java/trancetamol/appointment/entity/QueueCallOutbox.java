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
        name = "queue_call_outbox",
        indexes = {
                @Index(
                        name = "idx_queue_call_event_pending",
                        columnList = "batch_delivered, notification_delivered"
                )
        }
)
public class QueueCallOutbox {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "batch_event_id", nullable = false, unique = true)
    private UUID batchEventId;

    @Column(name = "notification_event_id", nullable = false, unique = true)
    private UUID notificationEventId;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "entry_id", nullable = false)
    private UUID entryId;

    @Column(name = "appointment_id")
    private UUID appointmentId;

    @Column(name = "doctor_id", nullable = false)
    private UUID doctorId;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Column(name = "called_at", nullable = false)
    private Instant calledAt;

    @Column(name = "batch_delivered", nullable = false)
    private boolean batchDelivered = false;

    @Column(name = "notification_delivered", nullable = false)
    private boolean notificationDelivered = false;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /*
     * Nullable so existing outbox rows can be treated as immediately
     * eligible without requiring a timestamp backfill first.
     */
    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;

    @Column(name = "lease_owner")
    private UUID leaseOwner;

    @Column(name = "lease_until")
    private Instant leaseUntil;

    /*
     * Nullable for compatibility with existing rows.
     * A null value means no recorded failures.
     */
    @Column(name = "attempts")
    private Integer attempts = 0;

    @Version
    private long version;

    public QueueCallOutbox(
            QueueSession session,
            QueueEntry entry
    ) {
        this.batchEventId = UUID.randomUUID();
        this.notificationEventId = UUID.randomUUID();

        this.sessionId = session.getId();
        this.entryId = entry.getId();
        this.appointmentId = entry.getAppointmentId();
        this.doctorId = session.getDoctorId();
        this.patientId = entry.getPatientId();

        this.calledAt = Instant.now();
        this.createdAt = calledAt;
        this.nextAttemptAt = calledAt;
    }

    public void claim(UUID workerId, Instant leaseExpiry) {
        this.leaseOwner = workerId;
        this.leaseUntil = leaseExpiry;
    }

    public boolean ownedBy(UUID workerId, Instant now) {
        return workerId != null
                && workerId.equals(leaseOwner)
                && leaseUntil != null
                && leaseUntil.isAfter(now);
    }

    public void renewLease(Instant leaseExpiry) {
        this.leaseUntil = leaseExpiry;
    }

    public void markBatchDelivered() {
        this.batchDelivered = true;
    }

    public void markNotificationDelivered() {
        this.notificationDelivered = true;
    }

    public boolean fullyDelivered() {
        return batchDelivered && notificationDelivered;
    }

    public void releaseLease() {
        this.leaseOwner = null;
        this.leaseUntil = null;
    }

    public void recordFailure(Instant now) {
        int previousAttempts = attempts == null ? 0 : attempts;

        this.attempts = previousAttempts >= 30
                ? 30
                : previousAttempts + 1;

        // 5, 10, 20, 40, 80, 160, then 300 seconds.
        long delaySeconds = Math.min(
                300L,
                5L * (1L << Math.min(this.attempts - 1, 6))
        );

        this.nextAttemptAt = now.plusSeconds(delaySeconds);
        releaseLease();
    }
}