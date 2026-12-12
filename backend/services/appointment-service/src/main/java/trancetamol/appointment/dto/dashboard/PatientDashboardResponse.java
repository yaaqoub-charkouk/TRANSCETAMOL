package trancetamol.appointment.dto.dashboard;

public record PatientDashboardResponse(
        DashboardAppointmentsResponse appointments,
        DashboardQueueResponse queue
) {}