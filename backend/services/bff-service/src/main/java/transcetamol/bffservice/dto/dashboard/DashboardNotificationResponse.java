package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class DashboardNotificationResponse {

    private UUID notificationId;

    private String type;

    private String title;

    private LocalDateTime createdAt;

    private LocalDateTime readAt;

    // Nullable when the notification has no related destination.
    private DashboardTargetResponse target;
}