package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.bffservice.enums.QueueEntryStatus;
import transcetamol.bffservice.enums.QueueSessionStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class DashboardQueueEntryResponse { // todo: think about it in appointment : allow standBy or not

    private UUID queueEntryId;


    private UUID appointmentId;// null for a walk-in.

    private UUID doctorId;

    private DashboardDoctorResponse doctor;

    // Allows the frontend to display "Queue paused".
    private QueueSessionStatus sessionStatus;

    private QueueEntryStatus queueStatus;

    // Null when the estimate is unavailable.
    private Integer serviceTurnsBefore;

    private LocalDateTime estimatedFrom;

    private LocalDateTime estimatedTo;

    private LocalDateTime lastUpdatedAt;
}