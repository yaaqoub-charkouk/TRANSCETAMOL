package trancetamol.appointment.entity;


import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Time;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@NoArgsConstructor
@Entity
public class WeeklyAvailability {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID            id;

    @Column(nullable = false)
    private UUID            doctorId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private DayOfWeek       dayOfWeek;

    @Column(nullable = false)
    private LocalTime       startTime;

    @Column(nullable = false)
    private LocalTime       endTime;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant         createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant         updatedAt;

    public WeeklyAvailability(UUID doctorId, DayOfWeek dayOfWeek,
                               LocalTime   startTime,  LocalTime   endTime
                                ){
        this.doctorId = doctorId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;

    }

    public void updateWeeklyAvailability(DayOfWeek dayOfWeek,
                                         LocalTime   startTime,  LocalTime   endTime)
    {
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }


}
