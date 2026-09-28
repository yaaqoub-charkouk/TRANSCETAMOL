package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.bffservice.enums.ReminderState;
import transcetamol.bffservice.enums.ReminderType;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class DashboardReminderResponse {

    private ReminderType type;

    private UUID vaccinationId;

    private String vaccineName;

    private LocalDate dueDate;

    private ReminderState state;
}