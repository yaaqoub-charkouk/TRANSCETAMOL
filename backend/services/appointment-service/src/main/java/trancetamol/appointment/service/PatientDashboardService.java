package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import trancetamol.appointment.dto.dashboard.*;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientDashboardService {

    private final PatientDashboardAppointmentsService
            appointmentsService;

    private final PatientDashboardQueueService
            queueService;

    @Transactional(readOnly = true)
    public PatientDashboardResponse getDashboard(UUID patientId) {

        DashboardAppointmentsResponse appointments =
                appointmentsService.getAppointments(patientId);

        DashboardQueueResponse queue =
                queueService.getQueue(patientId);

        return new PatientDashboardResponse(
                appointments,
                queue
        );
    }
}