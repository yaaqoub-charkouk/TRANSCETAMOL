package trancetamol.appointment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import trancetamol.appointment.enums.BookingMode;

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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingMode bookingMode;

    @Column(nullable = false)
    private int approvalHoldMinutes;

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
                                int  lateGraceMinutes)
    {
        this.doctorId = doctorId;
        this.timeZone = timeZone;
        this.slotDurationMinutes = slotDurationMinutes;
        this.lateGraceMinutes = lateGraceMinutes;
        this.bookingMode = BookingMode.SECRETARY_APPROVAL_REQUIRED;
        this.approvalHoldMinutes = 60;
    }

    //ADTODO: NEEDED??
    public void updatePolicy(
            String timeZone,
            int slotDurationMinutes,
            int lateGraceMinutes) {

        this.timeZone = timeZone;
        this.slotDurationMinutes = slotDurationMinutes;
        this.lateGraceMinutes = lateGraceMinutes;
    }
}
