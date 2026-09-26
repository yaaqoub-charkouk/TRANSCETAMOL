package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.bffservice.enums.DashboardTargetType;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class DashboardTargetResponse {

    private DashboardTargetType type;

    private UUID id;
}