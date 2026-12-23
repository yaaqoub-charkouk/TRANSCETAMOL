package transcetamol.bffservice.dto.external;


import transcetamol.bffservice.dto.dashboard.DashboardSlotResponse;
import transcetamol.bffservice.enums.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


public record AppointmentDashboard(
        Appointments appointments,
        Queue queue
) {

    // A missing list means the section is incomplete. An empty list is valid.
    public AppointmentDashboard {

        if (appointments != null && (appointments.upcomingAppointments() == null
                || appointments.pendingRequests() == null
                || appointments.upcomingAppointments().stream().anyMatch(visit ->
                        visit == null || visit.doctorId() == null)
                || appointments.pendingRequests().stream().anyMatch(request ->
                        request == null || request.doctorId() == null || request.requestedSlot() == null))) {
            appointments = null;
        }

        if (queue != null && (queue.entries() == null || queue.entries().stream()
                .anyMatch(entry -> entry == null || entry.doctorId() == null))) {
            queue = null;
        }
    }


    public record Appointments(
            long upcomingCount,
            List<UpcomingAppointment> upcomingAppointments,
            long pendingRequestCount,
            List<PendingRequest> pendingRequests
    ) {}


    public record UpcomingAppointment(
            UUID appointmentId,
            UUID doctorId,
            LocalDateTime scheduledStart,
            LocalDateTime scheduledEnd,
            AppointmentMode mode,
            AppointmentStatus status
    ) {}


    public record PendingRequest(
            UUID requestId,
            AppointmentRequestType type,
            UUID doctorId,
            AppointmentRequestStatus status,
            Slot requestedSlot,
            Slot alternativeSlot,
            LocalDateTime expiresAt,
            UUID originalAppointmentId
    ) {}


    public record Slot(
            LocalDateTime startsAt,
            LocalDateTime endsAt,
            AppointmentMode mode
    ) {

        public DashboardSlotResponse toResponse() {

            return new DashboardSlotResponse(startsAt, endsAt, mode);
        }
    }


    public record Queue(
            List<QueueEntry> entries
    ) {}


    public record QueueEntry(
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
}
