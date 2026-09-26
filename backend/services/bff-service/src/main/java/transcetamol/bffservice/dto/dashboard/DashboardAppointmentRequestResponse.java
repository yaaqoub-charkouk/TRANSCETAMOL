package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.bffservice.enums.AppointmentRequestStatus;
import transcetamol.bffservice.enums.AppointmentRequestType;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class DashboardAppointmentRequestResponse {

    private UUID requestId;

    private AppointmentRequestType type;

    private UUID doctorId;

    private DashboardDoctorResponse doctor;

    private AppointmentRequestStatus status;

    private DashboardSlotResponse requestedSlot;

    private DashboardSlotResponse alternativeSlot; // todo: add it in appointement design 

    private LocalDateTime expiresAt;

    private UUID originalAppointmentId;
}