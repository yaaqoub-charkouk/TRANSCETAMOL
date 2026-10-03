package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class DashboardNotificationsResponse {

    // All unread notifications, not just the preview.
    private long unreadCount;

    // Latest five notifications, newest first.
    private List<DashboardNotificationResponse> items;
}