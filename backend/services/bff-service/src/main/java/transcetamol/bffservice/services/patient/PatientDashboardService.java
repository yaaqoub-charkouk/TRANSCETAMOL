package transcetamol.bffservice.services.patient;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import transcetamol.bffservice.clients.DashboardClient;
import transcetamol.bffservice.dto.dashboard.*;
import transcetamol.bffservice.dto.external.AppointmentDashboard;
import transcetamol.bffservice.enums.AppointmentMode;
import transcetamol.bffservice.enums.DashboardSectionStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;


@Service
@RequiredArgsConstructor
public class PatientDashboardService {

    private final DashboardClient dashboardClient;
    private final ExecutorService dashboardExecutor;


    public PatientDashboardResponse getDashboard(
            UUID patientId,
            String token
    ) {

        var reminders = CompletableFuture.supplyAsync(
                () -> dashboardClient.getReminders(patientId, token),
                dashboardExecutor
        );

        var messages = CompletableFuture.supplyAsync(
                () -> dashboardClient.getMessages(token),
                dashboardExecutor
        );

        AppointmentDashboard dashboard = dashboardClient.getAppointmentDashboard(
                patientId,
                token
        );

        DashboardAppointmentsResponse appointments = null;
        DashboardQueueResponse queue = null;

        if (dashboard != null) {
            var addresses = loadOfficeAddresses(dashboard.appointments());
            var doctors = dashboardClient.getDoctors(collectDoctorIds(dashboard));

            appointments = mapAppointments(dashboard.appointments(), doctors, addresses);
            queue = mapQueue(dashboard.queue(), doctors);
        }

        var reminderSection = section(reminders.join());
        var messageSection = section(messages.join());

        return new PatientDashboardResponse(
                LocalDateTime.now(),
                section(appointments),
                section(queue),
                reminderSection,
                messageSection
        );
    }


    private Set<UUID> collectDoctorIds(
            AppointmentDashboard dashboard
    ) {

        Set<UUID> doctorIds = new HashSet<>();
        var appointments = dashboard.appointments();

        if (appointments != null) {
            appointments.upcomingAppointments().forEach(item -> doctorIds.add(item.doctorId()));
            appointments.pendingRequests().forEach(item -> doctorIds.add(item.doctorId()));
        }

        if (dashboard.queue() != null) {
            dashboard.queue().entries().forEach(entry -> doctorIds.add(entry.doctorId()));
        }

        return doctorIds;
    }


    // The batch summary omits the address. Only in-person visits need it.
    private Map<UUID, CompletableFuture<String>> loadOfficeAddresses(
            AppointmentDashboard.Appointments appointments
    ) {

        Map<UUID, CompletableFuture<String>> addresses = new HashMap<>();

        if (appointments != null) {
            for (var visit : appointments.upcomingAppointments()) {
                if (visit.mode() == AppointmentMode.IN_PERSON) {
                    addresses.computeIfAbsent(visit.doctorId(), id -> CompletableFuture.supplyAsync(
                            () -> dashboardClient.getOfficeAddress(id),
                            dashboardExecutor
                    ));
                }
            }
        }

        return addresses;
    }


    private DashboardAppointmentsResponse mapAppointments(
            AppointmentDashboard.Appointments appointments,
            Map<UUID, DashboardDoctorResponse> doctors,
            Map<UUID, CompletableFuture<String>> addresses
    ) {

        if (appointments == null) {
            return null;
        }

        var upcoming = appointments.upcomingAppointments().stream()
                .map(visit -> new DashboardAppointmentResponse(
                        visit.appointmentId(),
                        visit.doctorId(),
                        doctors.get(visit.doctorId()),
                        visit.scheduledStart(),
                        visit.scheduledEnd(),
                        visit.mode(),
                        visit.status(),
                        visit.mode() == AppointmentMode.IN_PERSON
                                ? addresses.get(visit.doctorId()).join() : null
                ))
                .toList();

        var pending = appointments.pendingRequests().stream()
                .map(request -> new DashboardAppointmentRequestResponse(
                        request.requestId(),
                        request.type(),
                        request.doctorId(),
                        doctors.get(request.doctorId()),
                        request.status(),
                        request.requestedSlot().toResponse(),
                        request.alternativeSlot() == null ? null : request.alternativeSlot().toResponse(),
                        request.expiresAt(),
                        request.originalAppointmentId()
                ))
                .toList();

        return new DashboardAppointmentsResponse(
                appointments.upcomingCount(),
                upcoming,
                appointments.pendingRequestCount(),
                pending
        );
    }


    private DashboardQueueResponse mapQueue(
            AppointmentDashboard.Queue queue,
            Map<UUID, DashboardDoctorResponse> doctors
    ) {

        if (queue == null) {
            return null;
        }

        var entries = queue.entries().stream()
                .map(entry -> new DashboardQueueEntryResponse(
                        entry.queueEntryId(),
                        entry.appointmentId(),
                        entry.doctorId(),
                        doctors.get(entry.doctorId()),
                        entry.sessionStatus(),
                        entry.queueStatus(),
                        entry.serviceTurnsBefore(),
                        entry.estimatedFrom(),
                        entry.estimatedTo(),
                        entry.lastUpdatedAt()
                ))
                .toList();

        return new DashboardQueueResponse(entries);
    }


    private <T> DashboardSectionResponse<T> section(
            T data
    ) {

        DashboardSectionStatus status = data == null
                ? DashboardSectionStatus.UNAVAILABLE
                : DashboardSectionStatus.AVAILABLE;

        return new DashboardSectionResponse<>(status, data);
    }
}
