package trancetamol.appointment.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;

import java.sql.Time;

@Entity
public class WeeklyAvailability {

    @Id
    private String id;

    private String doctorId;

    private String dayOfWeek;

    private Time   startTime;
    private Time   endTime;
}
