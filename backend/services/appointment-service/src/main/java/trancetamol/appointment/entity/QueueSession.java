package trancetamol.appointment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import trancetamol.appointment.enums.QueueSessionStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor
@Table(
        name = "queue_sessions",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_doctor_session_date",
                columnNames = {"doctor_id", "session_date"}
        )
)
public class QueueSession {

    @Id
    private UUID                id;

    @Column(nullable = false)
    private UUID                doctorId;

    @Column(nullable = false)
    private LocalDate           sessionDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QueueSessionStatus  status;

    @Column(nullable = false)
    private int                 nextPosition;

    @Version
    private int                 version;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private Instant             createdAt;


    @Column(nullable = false)
    @UpdateTimestamp
    private Instant             updateAt;

    //keep??
    public QueueSession(UUID doctorId, LocalDate sessionDate) {
        this.id = UUID.randomUUID();
        this.doctorId = doctorId;
        this.sessionDate = sessionDate;
        this.status = QueueSessionStatus.OPEN;
        this.nextPosition = 1;
    }

    public int allocatePosition() {
        if (status != QueueSessionStatus.OPEN) {
            throw new IllegalStateException("Queue is not open");
        }

        return nextPosition++;
    }

    public void changeStatus(QueueSessionStatus newStatus) {
        this.status = newStatus;
    }
}