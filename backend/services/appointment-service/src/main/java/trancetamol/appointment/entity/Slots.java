package trancetamol.appointment.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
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
    private UUID            id;

    @Column(nullable = false)
    private UUID            doctorId;

    @Column(nullable = false)
    private Instant startTime;

    @Column(nullable = false)
    private Instant   endTime;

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

    public Slots(UUID doctorId, Instant startTime,
                 Instant endTime){
        this.doctorId = doctorId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = SlotStatus.AVAILABLE;
    }

    public void updateSlots(Instant startTime,
                 Instant endTime, SlotStatus  status){
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public void markBooked() {
        if (this.status != SlotStatus.RESERVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Slot is not reserved"
            );
        }

        this.status = SlotStatus.BOOKED;
    }

    public void markAvailable() {
        if (this.status != SlotStatus.RESERVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Slot is not reserved"
            );
        }

        this.status = SlotStatus.AVAILABLE;
    }

    public void markReserved() {
        if (status != SlotStatus.AVAILABLE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Slot is not available"
            );
        }

        this.status = SlotStatus.RESERVED;
    }


    public void releaseReservation(boolean stillAvailable) {

        if (status != SlotStatus.RESERVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Slot is not reserved"
            );
        }

        this.status = stillAvailable
                ? SlotStatus.AVAILABLE
                : SlotStatus.BLOCKED;
    }

    public void releaseAfterCancellation(boolean stillAvailable) {

        if (status != SlotStatus.RESERVED
                && status != SlotStatus.BOOKED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only reserved or booked slots can be released"
            );
        }

        this.status = stillAvailable
                ? SlotStatus.AVAILABLE
                : SlotStatus.BLOCKED;
    }

}
