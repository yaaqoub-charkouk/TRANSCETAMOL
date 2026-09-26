package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class DashboardAppointmentsResponse {

    private long upcomingCount;

    // Up to three confirmed upcoming appointments.
    private List<DashboardAppointmentResponse> upcomingAppointments;

    private long pendingRequestCount;

    // Up to three pending requests or proposed alternatives.
    private List<DashboardAppointmentRequestResponse> pendingRequests;
}
