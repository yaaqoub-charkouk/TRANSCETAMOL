package trancetamol.appointment.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import trancetamol.appointment.enums.AvailabilityExceptionType;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
public class AvailabilityExceptions {

    @Id
    private String          id;

    private String          doctorId;

    private LocalDateTime   exceptionDate;

    private AvailabilityExceptionType type;

    private LocalDateTime   startTime;

    private LocalDateTime   endTime;

    private String          reason;

    private LocalDateTime   createdAt;
}
