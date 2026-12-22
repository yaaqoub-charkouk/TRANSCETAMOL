package transcetamol.bffservice.dto.dashboard;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@Setter
public class PatientDashboardResponse {

    private LocalDateTime       generatedAt;

//    private DashboardSectionResponse<DashboardPatientResponse> patient; already cached by the frontend

    private DashboardSectionResponse<DashboardAppointmentsResponse> appointments;

    private DashboardSectionResponse<DashboardQueueResponse> queue;

    private DashboardSectionResponse<DashboardRemindersResponse> reminders;

    private DashboardSectionResponse<DashboardMessagesResponse> messages;

}
