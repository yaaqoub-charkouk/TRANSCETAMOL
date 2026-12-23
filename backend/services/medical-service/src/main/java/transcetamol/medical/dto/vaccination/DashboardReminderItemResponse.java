package transcetamol.medical.dto.vaccination;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.medical.enums.DashboardReminderState;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class DashboardReminderItemResponse {

    private UUID vaccinationId;

    private String vaccineName;

    private LocalDate dueDate;

    private DashboardReminderState state;
}
