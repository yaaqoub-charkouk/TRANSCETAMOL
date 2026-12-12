
package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import trancetamol.appointment.entity.Appointments;
import trancetamol.appointment.entity.AppointmentRequestEntity;
import trancetamol.appointment.enums.AppointmentRequestStatus;
import trancetamol.appointment.enums.AppointmentStatus;
import trancetamol.appointment.repositories.*;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AppointmentExpirationScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(
                    AppointmentExpirationScheduler.class
            );

    private final AppointmentRequestRepository requestRepository;
    private final AppointmentsRepository appointmentsRepository;
    private final AppointmentExpirationService expirationService;

    private static final Duration NO_SHOW_GRACE =
            Duration.ofMinutes(60);

    @Scheduled(fixedDelayString = "${appointment.expiration-poll-ms:30000}")
    public void expirePendingRequests() {

        List<AppointmentRequestEntity> requests =
                requestRepository
                        .findTop50ByStatusAndExpiresAtBeforeOrderByExpiresAtAsc(
                                AppointmentRequestStatus.PENDING_APPROVAL,
                                Instant.now()
                        );

        for (AppointmentRequestEntity request : requests) {
            try {
                expirationService.expireRequest(request.getId());

            } catch (Exception ex) {
                log.error(
                        "Could not expire appointment request {}",
                        request.getId(),
                        ex
                );
            }
        }
    }

    @Scheduled(fixedDelayString = "${appointment.expiration-poll-ms:30000}")
    public void finalizeUnattendedAppointments() {

        Instant cutoff = Instant.now().minus(NO_SHOW_GRACE);

        List<Appointments> appointments =
                appointmentsRepository.findUnattendedAppointments(
                        AppointmentStatus.CONFIRMED,
                        cutoff,
                        PageRequest.of(0, 50)
                );

        for (Appointments appointment : appointments) {
            try {
                expirationService.finalizeUnattendedAppointment(
                        appointment.getId(),
                        cutoff
                );

            } catch (Exception ex) {
                log.error(
                        "Could not finalize appointment {}",
                        appointment.getId(),
                        ex
                );
            }
        }
    }
}
