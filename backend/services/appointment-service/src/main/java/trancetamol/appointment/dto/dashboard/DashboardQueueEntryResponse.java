package trancetamol.appointment.dto.dashboard;

import java.time.LocalDateTime;
import java.util.UUID;

import trancetamol.appointment.enums.QueueSessionStatus;
import trancetamol.appointment.enums.QueueEntryStatus;

public record DashboardQueueEntryResponse(
        UUID queueEntryId,
        UUID appointmentId,
        UUID doctorId,
        QueueSessionStatus sessionStatus,
        QueueEntryStatus queueStatus,
        Integer serviceTurnsBefore,
        LocalDateTime estimatedFrom,
        LocalDateTime estimatedTo,
        LocalDateTime lastUpdatedAt
) {}