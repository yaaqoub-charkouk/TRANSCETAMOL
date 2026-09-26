package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
@AllArgsConstructor
public class DashboardRemindersResponse {

//    private LocalDate referenceDate;
//
//    // Inclusive end of the upcoming reminder window.
//    private LocalDate windowEndDate;

    // Includes overdue and upcoming reminders in the selected window.
    private long totalCount;

    private long overdueCount;

    // Up to three reminders, ordered by due date.
    private List<DashboardReminderResponse> items;
}