package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class DashboardQueueResponse {
    // todo : still need to think about the queue logic .

    private List<DashboardQueueEntryResponse> entries;
}