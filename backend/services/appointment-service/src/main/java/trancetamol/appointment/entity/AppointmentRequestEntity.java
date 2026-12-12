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

@Entity
@Getter
@NoArgsConstructor
@Table(name = "appointment_requests")
public class AppointmentRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID doctorId;

    @Column(nullable = false)
    private UUID patientId;

    @Column(nullable = false)
    private UUID requestedSlotId;

    @Column(nullable = false)
    private Instant requestedStart;

    @Column(nullable = false)
    private Instant requestedEnd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentMode mode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentRequestType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentRequestStatus status;

    @Column(nullable = false)
    private Instant expiresAt;

    private UUID originalAppointmentId;

    //keep??
    private UUID alternativeSlotId;

    private Instant alternativeStart;

    private Instant alternativeEnd;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @Version
    private int version;

    public AppointmentRequestEntity(
            UUID doctorId,
            UUID patientId,
            Slots slot,
            AppointmentMode mode,
            Instant expiresAt
    ) {
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.requestedSlotId = slot.getId();
        this.requestedStart = slot.getStartTime();
        this.requestedEnd = slot.getEndTime();
        this.mode = mode;
        this.type = AppointmentRequestType.CREATE;
        this.status = AppointmentRequestStatus.PENDING_APPROVAL;
        this.expiresAt = expiresAt;
    }

    public static AppointmentRequestEntity forReschedule(
            Appointments original,
            Slots newSlot,
            Instant expiresAt
    ) {
        AppointmentRequestEntity request =
                new AppointmentRequestEntity(
                        original.getDoctorId(),
                        original.getPatientId(),
                        newSlot,
                        original.getMode(),
                        expiresAt
                );

        request.type = AppointmentRequestType.RESCHEDULE;
        request.originalAppointmentId = original.getId();

        return request;
    }

    public void approve() {
        if (status != AppointmentRequestStatus.PENDING_APPROVAL) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request cannot be approved"
            );
        }

        if (!expiresAt.isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request has expired"
            );
        }

        status = AppointmentRequestStatus.APPROVED;
    }

    public void reject() {
        if (status != AppointmentRequestStatus.PENDING_APPROVAL
                && status != AppointmentRequestStatus.ALTERNATIVE_PROPOSED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request cannot be rejected"
            );
        }

        status = AppointmentRequestStatus.REJECTED;
    }

    public void expire() {
        if (status != AppointmentRequestStatus.PENDING_APPROVAL) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending requests can expire"
            );
        }

        if (expiresAt.isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request has not expired yet"
            );
        }

        status = AppointmentRequestStatus.EXPIRED;
    }
}