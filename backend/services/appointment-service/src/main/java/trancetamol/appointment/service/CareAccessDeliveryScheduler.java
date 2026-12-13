
package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import trancetamol.appointment.dto.request.CareAppointmentAccessRequest;
import trancetamol.appointment.entity.CareAccessOutbox;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CareAccessDeliveryScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(
                    CareAccessDeliveryScheduler.class
            );

    private final CareAccessOutboxStore outboxStore;
    private final KeycloakServiceTokenClient tokenClient;
    private final UserServiceClient userServiceClient;

    @Scheduled(fixedDelayString = "${care-access.poll-delay-ms:5000}")
    public void deliverPendingEvents() {

        UUID workerId = UUID.randomUUID();

        List<CareAccessOutbox> events =
                outboxStore.claimBatch(workerId);

        if (events.isEmpty()) {
            return;
        }

        String accessToken;

        try {
            accessToken = tokenClient.getAccessToken();
        } catch (Exception ex) {
            log.error(
                    "Unable to obtain Keycloak service token",
                    ex
            );

            for (CareAccessOutbox event : events) {
                outboxStore.fail(event.getId(), workerId);
            }

            return;
        }

        for (CareAccessOutbox event : events) {
            deliverOne(event, workerId, accessToken);
        }
    }

    private void deliverOne(
            CareAccessOutbox event,
            UUID workerId,
            String accessToken
    ) {
        try {
            CareAppointmentAccessRequest request =
                    new CareAppointmentAccessRequest(
                            event.getDoctorId(),
                            event.getPatientId(),
                            event.isGrantsAccess(),
                            event.getAppointmentVersion()
                    );

            userServiceClient.updateCareAccess(
                    event.getAppointmentId(),
                    request,
                    accessToken
            );

            outboxStore.acknowledge(event.getId(), workerId);

            log.info(
                    "Care access event delivered: {}",
                    event.getId()
            );

        } catch (Exception ex) {
            log.error(
                    "Care access delivery failed for event {}",
                    event.getId(),
                    ex
            );

            outboxStore.fail(event.getId(), workerId);
        }
    }
}
