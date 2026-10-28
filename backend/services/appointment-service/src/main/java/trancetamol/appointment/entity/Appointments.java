package trancetamol.appointment.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import trancetamol.appointment.enums.AppointmentStatus;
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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CancellationReason reason;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private Instant         createdAt;


    @Column(nullable = false)
    @UpdateTimestamp
    private Instant         updateAt;

    @Version
    private int             version;

    public Appointments(UUID  slotId, UUID doctorId,
                        UUID  patientId,
                        AppointmentStatus status, CancellationReason reason
                        ){
        this.slotId =slotId;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.status = status;
        this.reason = reason;
    }

    public void updateAppointments(AppointmentStatus status,
                                   CancellationReason reason
                        ){
        this.status = status;
        this.reason = reason;
    }

}
