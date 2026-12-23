package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.bffservice.enums.AppointmentMode;
import transcetamol.bffservice.enums.AppointmentStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class DashboardAppointmentResponse {

    private UUID appointmentId;

    private UUID doctorId;

    private DashboardDoctorResponse doctor;

    private LocalDateTime scheduledStart;

    private LocalDateTime scheduledEnd;

    private AppointmentMode mode;

    private AppointmentStatus status;

    private String officeAddress;
}
