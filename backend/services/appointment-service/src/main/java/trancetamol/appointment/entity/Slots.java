package trancetamol.appointment.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import trancetamol.appointment.enums.SlotStatus;

import java.sql.Time;

@Entity
public class Slots {

    @Id
    private String Id;

    private String doctorId;

    private Time startTime;
    private Time   endTime;

    private SlotStatus  status;

    private int version;


}
