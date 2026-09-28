package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DashboardMessagesResponse {

    // Unread incoming doctor messages in accessible conversations.
    // Excludes the patient's own messages and AI conversations.
    private long unreadMessageCount;
}