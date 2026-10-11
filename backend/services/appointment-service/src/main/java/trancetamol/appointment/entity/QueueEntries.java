package trancetamol.appointment.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import trancetamol.appointment.enums.QueueEntryStatus;

import java.time.LocalDateTime;

@Entity
public class QueueEntries {

    @Id
    private String          Id;

    private String          queueSessionId;

    private String          appointmentId;

    private String          patientId;

    private QueueEntryStatus status;

    private LocalDateTime   scheduledAt;
    private LocalDateTime   arrivedAt;
    private LocalDateTime   calledAt;
    private LocalDateTime   startedAt;
    private LocalDateTime   completedAt;

    private int             missedTurnCount;
    private int             version;

}
