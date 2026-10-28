package trancetamol.appointment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Getter
@NoArgsConstructor
@Entity
public class DoctorSchedulePolicy {

    @Id
    private UUID doctorId;

    @Column(nullable = false)
    private String  timeZone;

    @Column(nullable = false)
    private int  slotDurationMinutes;

    @Column(nullable = false)
    private int  lateGraceMinutes;

    @Column(nullable = false)
    private int  bookingHorizonDays;

    @Version
    private Long  version;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    public DoctorSchedulePolicy(UUID doctorId,
                                String  timeZone,
                                int  slotDurationMinutes,
                                int  lateGraceMinutes,
                                int  bookingHorizonDays)
    {
        this.doctorId = doctorId;
        this.timeZone = timeZone;
        this.slotDurationMinutes = slotDurationMinutes;
        this.lateGraceMinutes = lateGraceMinutes;
        this.bookingHorizonDays = bookingHorizonDays;
    }

    public void updatePolicy(
            String timeZone,
            int slotDurationMinutes,
            int lateGraceMinutes,
            int bookingHorizonDays) {

        this.timeZone = timeZone;
        this.slotDurationMinutes = slotDurationMinutes;
        this.lateGraceMinutes = lateGraceMinutes;
        this.bookingHorizonDays = bookingHorizonDays;
    }
}
