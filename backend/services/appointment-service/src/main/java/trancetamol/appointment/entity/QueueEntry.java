package trancetamol.appointment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import trancetamol.appointment.enums.QueueEntryStatus;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor
@Table(
        name = "queue_entries",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_queue_appointment",
                columnNames = "appointment_id"
        )
)
public class QueueEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID sessionId;

    @Column(nullable = false)
    private UUID appointmentId;

    @Column(nullable = false)
    private UUID patientId;

    @Column(nullable = false)
    private int position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QueueEntryStatus status;

    @CreationTimestamp
    private Instant checkedInAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    //ADTODO: SHOULD WE ADD     @CreationTimestamp ??
    private Instant startedAt;


    private Instant completedAt;

    @Version
    private int version;

    public QueueEntry(
            UUID sessionId,
            UUID appointmentId,
            UUID patientId,
            int position
    ) {
        this.sessionId = sessionId;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.position = position;
        this.status = QueueEntryStatus.WAITING;
    }


    public void call() {
        if (status != QueueEntryStatus.WAITING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only waiting patients can be called"
            );
        }

        status = QueueEntryStatus.CALLED;
    }

    public void markStartPending() {

        if (status != QueueEntryStatus.CALLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only called patients can be marked ready to start"
            );
        }

        status = QueueEntryStatus.START_PENDING;
    }

    public void startConsultation() {
        if (status != QueueEntryStatus.CALLED
                && status != QueueEntryStatus.START_PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Patient must be called before consultation"
            );
        }

        status = QueueEntryStatus.IN_CONSULTATION;
        startedAt = Instant.now();
    }

    public void complete() {
        if (status != QueueEntryStatus.IN_CONSULTATION) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Consultation is not in progress"
            );
        }

        status = QueueEntryStatus.COMPLETED;
        completedAt = Instant.now();
    }

    public void markMissed() {
        if (status != QueueEntryStatus.CALLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only called patients can miss their turn"
            );
        }

        status = QueueEntryStatus.DEFERRED;
    }

    public void rejoin(int newPosition) {
        if (status != QueueEntryStatus.DEFERRED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only deferred patients can rejoin"
            );
        }

        if (newPosition <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Queue position must be positive"
            );
        }

        position = newPosition;
        status = QueueEntryStatus.WAITING;
        startedAt = null;
    }

}