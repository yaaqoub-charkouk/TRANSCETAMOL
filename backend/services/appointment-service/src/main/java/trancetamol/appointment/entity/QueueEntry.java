package trancetamol.appointment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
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

    public void start() {
        if (status != QueueEntryStatus.WAITING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only waiting patients can be called"
            );
        }

        status = QueueEntryStatus.IN_PROGRESS;
        startedAt = Instant.now();
    }

    public void complete() {
        if (status != QueueEntryStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Consultation is not in progress"
            );
        }

        status = QueueEntryStatus.COMPLETED;
        completedAt = Instant.now();
    }

    public void markMissed() {
        if (status != QueueEntryStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only the called patient can miss their turn"
            );
        }

        status = QueueEntryStatus.MISSED;
    }

    public void rejoin(int newPosition) {
        if (status != QueueEntryStatus.MISSED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only missed patients can rejoin"
            );
        }

        position = newPosition;
        status = QueueEntryStatus.WAITING;
        startedAt = null;
    }
}