package trancetamol.appointment.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DoctorSchedulePolicy {

    @Id
    public String doctorId;

    private  String  timeZone;
    private  int  slotDurationMinutes;
    private  int  cancellationDeadlineHours;
    private  int  lateGraceMinutes;
    private  int  bookingHorizonDays;
    private  int  version;
}
