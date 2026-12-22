package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class DashboardRemindersResponse {

    private long totalCount;

    private long overdueCount;

    // All outstanding reminders, ordered by due date and vaccination ID.
    private List<DashboardReminderResponse> items;
}
