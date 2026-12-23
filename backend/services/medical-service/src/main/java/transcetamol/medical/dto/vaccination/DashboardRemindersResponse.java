package transcetamol.medical.dto.vaccination;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class DashboardRemindersResponse {

    private long totalCount;

    private long overdueCount;

    private List<DashboardReminderItemResponse> items;
}
