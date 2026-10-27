package trancetamol.appointment.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import trancetamol.appointment.enums.QueueSessionStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor
public class QueueSessions {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID                id;

    @Column(nullable = false)
    private UUID              doctorId;

    @Column(nullable = false)
    private LocalDate           sessionDate;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private QueueSessionStatus  status;

    @Column(nullable = false)
    private LocalTime           startedAt;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private Instant             createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private Instant             updatedAt;

    @Version
    private Long                 version;

    public QueueSessions(UUID doctorId, LocalDate sessionDate,
                  QueueSessionStatus  status){

        this.doctorId = doctorId;
        this.sessionDate = sessionDate;
        this.status = status;

    }
    public void updateQueueSessions(LocalDate sessionDate,
                                    QueueSessionStatus  status,
                                    LocalTime           startedAt){

        this.sessionDate = sessionDate;
        this.status = status;
        this.startedAt = startedAt;

    }
}

