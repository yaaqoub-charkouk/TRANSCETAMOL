package trancetamol.appointment.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import trancetamol.appointment.enums.AppointmentStatus;
import trancetamol.appointment.enums.AttendanceIntent;
import trancetamol.appointment.enums.CancellationReason;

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
    private UUID  slotId;

    @Column(nullable = false)
    private UUID  doctorId;

    @Column(nullable = false)
    private UUID  patientId;

    @Column(nullable = false)
    private Instant startTime;

    @Column(nullable = false)
    private Instant   endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;


    @Enumerated(EnumType.STRING)
    private CancellationReason reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttendanceIntent attendanceIntent = AttendanceIntent.UNKNOWN;

    private Instant attendanceRespondedAt;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private Instant         createdAt;


    @Column(nullable = false)
    @UpdateTimestamp
    private Instant         updateAt;

    @Version
    private int             version;

    public Appointments(UUID  slotId, UUID doctorId,
                        UUID  patientId, Instant startTime, Instant   endTime,
                        AppointmentStatus status, CancellationReason reason
                        ){
        this.slotId =slotId;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.reason = reason;
    }

    public void updateAppointments(Instant startTime,
                                   Instant   endTime,
                                   AppointmentStatus status,
                                   CancellationReason reason
                        ){
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.reason = reason;
    }

    public void confirm() {

        if (status != AppointmentStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending appointments can be confirmed"
            );
        }

        this.status = AppointmentStatus.BOOKED;
        this.reason = null;
    }

    public void reject(CancellationReason reason) {

        if (status != AppointmentStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending appointments can be rejected"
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

    public void cancel(CancellationReason reason) {

        if (status != AppointmentStatus.PENDING
                && status != AppointmentStatus.BOOKED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending or booked appointments can be cancelled"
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

    public void reschedule(Slots newSlot) {

        if (status != AppointmentStatus.PENDING
                && status != AppointmentStatus.BOOKED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending or booked appointments can be rescheduled"
            );
        }

        if (!doctorId.equals(newSlot.getDoctorId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot reschedule with another doctor"
            );
        }

        this.slotId = newSlot.getId();
        this.startTime = newSlot.getStartTime();
        this.endTime = newSlot.getEndTime();
        this.status = AppointmentStatus.PENDING;
        this.reason = null;

        this.attendanceIntent = AttendanceIntent.UNKNOWN;
        this.attendanceRespondedAt = null;
    }

    public void updateAttendanceIntent(AttendanceIntent intent) {

        if (status != AppointmentStatus.BOOKED) {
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

        if (status != AppointmentStatus.BOOKED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only booked appointments can be completed"
            );
        }

        this.status = AppointmentStatus.COMPLETED;
    }

}
