package trancetamol.appointment.dto.dashboard;

import java.util.List;

public record DashboardAppointmentsResponse(
        long upcomingCount,
        List<DashboardUpcomingAppointmentResponse> upcomingAppointments,
        long pendingRequestCount,
        List<DashboardPendingRequestResponse> pendingRequests
) {}