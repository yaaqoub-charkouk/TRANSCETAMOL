
package trancetamol.appointment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import trancetamol.appointment.enums.*;

import java.time.Instant;
import java.util.UUID;

@NoArgsConstructor
@Getter
@Entity
public class Appointments {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID slotId;

    @Column(nullable = false)
    private UUID doctorId;

    @Column(nullable = false)
    private UUID patientId;

    @Column(nullable = false)
    private Instant startTime;

    @Column(nullable = false)
    private Instant endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;

    @Enumerated(EnumType.STRING)
    private CancellationReason reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttendanceIntent attendanceIntent = AttendanceIntent.UNKNOWN;

    private Instant attendanceRespondedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentMode mode;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    @Version
    private int version;

    public Appointments(
            UUID slotId,
            UUID doctorId,
            UUID patientId,
            Instant startTime,
            Instant endTime,
            AppointmentMode mode
    ) {
        this.slotId = slotId;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.mode = mode;
        this.status = AppointmentStatus.CONFIRMED;
    }

    public void cancel(CancellationReason reason) {

        if (status != AppointmentStatus.CONFIRMED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only confirmed appointments can be cancelled"
            );
        }

        if (reason == null) {
            throw new IllegalArgumentException(
                    "Cancellation reason cannot be null"
            );
        }

        this.status = AppointmentStatus.CANCELLED;
        this.reason = reason;
    }

    public void markRescheduled() {

        if (status != AppointmentStatus.CONFIRMED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only confirmed appointments can be rescheduled"
            );
        }

        this.status = AppointmentStatus.RESCHEDULED;
    }

    public void updateAttendanceIntent(AttendanceIntent intent) {

        if (status != AppointmentStatus.CONFIRMED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Attendance can only be updated for confirmed appointments"
            );
        }

        if (intent == null || intent == AttendanceIntent.UNKNOWN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Select COMING or NOT_COMING"
            );
        }

        if (!startTime.isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot update attendance after appointment start"
            );
        }

        this.attendanceIntent = intent;
        this.attendanceRespondedAt = Instant.now();
    }

    public void complete() {

        if (status != AppointmentStatus.CONFIRMED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only confirmed appointments can be completed"
            );
        }

        this.status = AppointmentStatus.FULFILLED;
    }

    //keep??
    public void markNoShow() {

        if (status != AppointmentStatus.CONFIRMED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only confirmed appointments can be marked as no-show"
            );
        }

        this.status = AppointmentStatus.NO_SHOW;
    }
}
