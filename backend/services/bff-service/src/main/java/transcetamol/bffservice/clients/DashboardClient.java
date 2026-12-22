package transcetamol.bffservice.clients;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import transcetamol.bffservice.dto.dashboard.*;
import transcetamol.bffservice.dto.external.AppointmentDashboard;
import transcetamol.bffservice.enums.ReminderState;
import transcetamol.bffservice.enums.ReminderType;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;


@Slf4j
@Component
@RequiredArgsConstructor
public class DashboardClient {

    private final RestClient client;

    @Value("${services.appointment}")
    private String appointmentUrl;

    @Value("${services.medical}")
    private String medicalUrl;

    @Value("${services.communication}")
    private String communicationUrl;

    @Value("${services.user}")
    private String userUrl;


    public AppointmentDashboard getAppointmentDashboard(
            UUID patientId,
            String token
    ) {

        return load("appointment dashboard", () -> client.get()
                .uri(appointmentUrl + "/internal/patients/{patientId}/dashboard", patientId)
                .headers(headers -> headers.setBearerAuth(token))
                .retrieve()
                .body(AppointmentDashboard.class));
    }


    public DashboardRemindersResponse getReminders(
            UUID patientId,
            String token
    ) {

        Reminders reminders = load("reminders", () -> client.get()
                .uri(medicalUrl + "/internal/patients/{patientId}/dashboard/reminders", patientId)
                .headers(headers -> headers.setBearerAuth(token))
                .retrieve()
                .body(Reminders.class));

        if (reminders == null || reminders.items() == null
                || reminders.totalCount() == null || reminders.overdueCount() == null
                || reminders.items().stream().anyMatch(Objects::isNull)) {
            return null;
        }

        List<DashboardReminderResponse> items = reminders.items().stream()
                .map(item -> new DashboardReminderResponse(
                        ReminderType.VACCINATION_DUE,
                        item.vaccinationId(),
                        item.vaccineName(),
                        item.dueDate(),
                        item.state()
                ))
                .toList();

        return new DashboardRemindersResponse(
                reminders.totalCount(),
                reminders.overdueCount(),
                items
        );
    }


    public DashboardMessagesResponse getMessages(
            String token
    ) {

        ChatSummary summary = load("doctor messages", () -> client.get()
                .uri(communicationUrl + "/api/chat/conversations/doctor-patient")
                .headers(headers -> headers.setBearerAuth(token))
                .retrieve()
                .body(ChatSummary.class));

        if (summary == null || summary.totalUnreadMessages() == null) {
            return null;
        }

        return new DashboardMessagesResponse(summary.totalUnreadMessages());
    }


    public Map<UUID, DashboardDoctorResponse> getDoctors(
            Set<UUID> doctorIds
    ) {

        if (doctorIds.isEmpty()) {
            return Map.of();
        }

        DoctorSummary[] summaries = load("doctor summaries", () -> client.post()
                .uri(userUrl + "/internal/doctors/summaries")
                .body(Map.of("doctorIds", doctorIds))
                .retrieve()
                .body(DoctorSummary[].class));

        Map<UUID, DashboardDoctorResponse> doctors = new HashMap<>();
        if (summaries != null) {
            for (DoctorSummary doctor : summaries) {
                if (doctor == null || doctor.id() == null) {
                    continue;
                }
                doctors.put(doctor.id(), new DashboardDoctorResponse(
                        doctor.firstName(),
                        doctor.lastName(),
                        doctor.specialty(),
                        doctor.profilePictureId()
                ));
            }
        }

        return doctors;
    }


    public String getOfficeAddress(
            UUID doctorId
    ) {

        DoctorProfile profile = load("office address", () -> client.get()
                .uri(userUrl + "/api/user/doctors/{id}/public", doctorId)
                .retrieve()
                .body(DoctorProfile.class));

        return profile == null ? null : profile.officeAddress();
    }


    private <T> T load(
            String source,
            Supplier<T> request
    ) {

        try {
            return request.get();
        } catch (RestClientException exception) {
            log.warn("Failed to load {} ({})", source, exception.getClass().getSimpleName());
            return null;
        }
    }


    private record Reminders(
            Long totalCount,
            Long overdueCount,
            List<Reminder> items
    ) {}


    private record Reminder(
            UUID vaccinationId,
            String vaccineName,
            LocalDate dueDate,
            ReminderState state
    ) {}


    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ChatSummary(Long totalUnreadMessages) {}


    private record DoctorSummary(
            UUID id,
            String firstName,
            String lastName,
            String specialty,
            UUID profilePictureId
    ) {}


    @JsonIgnoreProperties(ignoreUnknown = true)
    private record DoctorProfile(String officeAddress) {}
}
