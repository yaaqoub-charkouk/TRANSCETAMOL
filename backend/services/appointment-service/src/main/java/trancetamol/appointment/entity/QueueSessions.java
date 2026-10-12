package trancetamol.appointment.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import trancetamol.appointment.enums.QueueSessionStatus;

import java.time.LocalDateTime;

@Entity
public class QueueSessions {

    @Id
    private String              id;

    private String              doctorId;

    private LocalDateTime       sessionDate;

    private QueueSessionStatus  status;

    private int                 version;
    private LocalDateTime       startedAt;
}

