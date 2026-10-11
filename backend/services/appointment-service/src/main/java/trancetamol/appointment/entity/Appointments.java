package trancetamol.appointment.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import trancetamol.appointment.enums.AppointmentStatus;
import trancetamol.appointment.enums.CancellationReason;

import java.time.LocalDateTime;

@Entity
public class Appointments {

    @Id
    private String id;

    private String  slotId;
    private String  doctorId;
    private String  patientId;
    private AppointmentStatus status;
    private CancellationReason reason;

    private LocalDateTime createdAt;
    private LocalDateTime   updateAt;
    private int version;
}
