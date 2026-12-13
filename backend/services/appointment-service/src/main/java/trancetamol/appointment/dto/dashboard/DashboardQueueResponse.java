package trancetamol.appointment.dto.dashboard;

import java.util.List;

public record DashboardQueueResponse(
        List<DashboardQueueEntryResponse> entries
) {}