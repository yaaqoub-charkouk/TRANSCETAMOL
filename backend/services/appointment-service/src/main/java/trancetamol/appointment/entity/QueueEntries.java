package trancetamol.appointment.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import trancetamol.appointment.enums.QueueEntryStatus;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor
public class QueueEntries {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID             Id;

    @Column(nullable = false)
    private UUID             queueSessionId;

    @Column(nullable = false)
    private UUID             appointmentId;

    @Column(nullable = false)
    private UUID             patientId;

    @Column(nullable = false)
    private QueueEntryStatus status;

    @Column(nullable = false)
    private LocalDateTime   scheduledAt;

    @Column(nullable = false)
    private LocalDateTime   arrivedAt;

    @Column(nullable = false)
    private LocalDateTime   calledAt;

    @Column(nullable = false)
    private LocalDateTime   startedAt;

    @Column(nullable = false)
    private LocalDateTime   completedAt;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private Instant         createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private Instant         updatedAt;

    @Version
    private int             version;

    public QueueEntries(UUID queueSessionId,
                        UUID appointmentId,
                        UUID patientId,
                        QueueEntryStatus status,
                        LocalDateTime scheduledAt,
                        LocalDateTime arrivedAt,
                        LocalDateTime calledAt,
                        LocalDateTime startedAt,
                        LocalDateTime completedAt){
        this.queueSessionId = queueSessionId;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.status = status;
        this.scheduledAt = scheduledAt;
        this.arrivedAt = arrivedAt;
        this.calledAt = calledAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    public void updateQueueEntries(
                        QueueEntryStatus status,
                        LocalDateTime scheduledAt,
                        LocalDateTime arrivedAt,
                        LocalDateTime calledAt,
                        LocalDateTime startedAt,
                        LocalDateTime completedAt){
        this.status = status;
        this.scheduledAt = scheduledAt;
        this.arrivedAt = arrivedAt;
        this.calledAt = calledAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }




}
