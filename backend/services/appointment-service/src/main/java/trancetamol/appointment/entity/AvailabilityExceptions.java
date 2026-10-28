package trancetamol.appointment.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Temporal;
import org.hibernate.annotations.UpdateTimestamp;
import trancetamol.appointment.enums.AvailabilityExceptionType;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.UUID;

@Getter
@NoArgsConstructor
@Entity
public class AvailabilityExceptions {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID                        doctorId;

    @Column(nullable = false)
    private LocalDate                   exceptionDate;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AvailabilityExceptionType   type;

    @Column(nullable = false)
    private LocalTime                   startTime;

    @Column(nullable = false)
    private LocalTime                   endTime;

    @Column(nullable = false)
    private String                      reason;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant                     createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant                     updatedAt;

    public AvailabilityExceptions(UUID doctorId, LocalDate exceptionDate,
                                  AvailabilityExceptionType   type,
                                  LocalTime startTime,
                                  LocalTime endTime,
                                  String   reason){

        this.doctorId = doctorId;
        this.exceptionDate = exceptionDate;
        this.type = type;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reason = reason;

    }
    public void updateAvailabilityExceptions(LocalDate exceptionDate,
                                  AvailabilityExceptionType   type,
                                  LocalTime startTime,
                                  LocalTime endTime,
                                  String   reason){
        this.exceptionDate = exceptionDate;
        this.type = type;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reason = reason;

    }
}
