package trancetamol.appointment.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import trancetamol.appointment.enums.SlotStatus;

import java.sql.Time;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@NoArgsConstructor
@Getter
@Entity
@Table(name = "Slots", uniqueConstraints = {
                            @UniqueConstraint(
                                    name = "uq_start_at",
                                    columnNames = {"doctor_id", "start_time"})},
                       check =
                            @CheckConstraint(
                                    name = "ch_start_less_end",
                                    constraint = "start_time < end_time"))
public class Slots {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID            Id;

    @Column(nullable = false)
    private UUID            doctorId;

    @Column(nullable = false)
    private LocalDateTime   startTime;

    @Column(nullable = false)
    private LocalDateTime   endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SlotStatus      status;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant         createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant         updatedAt;

    @Version
    private int             version;

    public Slots(UUID doctorId, LocalDateTime startTime,
                 LocalDateTime endTime, SlotStatus  status){
        this.doctorId = doctorId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public void updateSlots(LocalDateTime startTime,
                 LocalDateTime endTime, SlotStatus  status){
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }




}
