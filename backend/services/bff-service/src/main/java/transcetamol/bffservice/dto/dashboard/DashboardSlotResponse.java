package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.bffservice.enums.AppointmentMode;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class DashboardSlotResponse {

    private LocalDateTime startsAt;

    private LocalDateTime endsAt;

    private AppointmentMode mode;
}