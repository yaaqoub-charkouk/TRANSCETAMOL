
package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import trancetamol.appointment.entity.Appointments;
import trancetamol.appointment.entity.AppointmentRequestEntity;
import trancetamol.appointment.entity.Slots;
import trancetamol.appointment.enums.AppointmentRequestStatus;
import trancetamol.appointment.enums.AppointmentStatus;
import trancetamol.appointment.enums.SlotStatus;
import trancetamol.appointment.repositories.*;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppointmentExpirationService {

    private final AppointmentRequestRepository requestRepository;
    private final AppointmentsRepository appointmentsRepository;
    private final SlotsRepository slotsRepository;
    private final QueueEntryRepository queueEntryRepository;
    private final CareAccessOutboxService careAccessOutboxService;

    @Transactional
    public void expireRequest(UUID requestId) {

        AppointmentRequestEntity request =
                requestRepository.findByIdForUpdate(requestId)
                        .orElse(null);

        if (request == null
                || request.getStatus()
                != AppointmentRequestStatus.PENDING_APPROVAL
                || request.getExpiresAt().isAfter(Instant.now())) {
            return;
        }

        Slots slot = slotsRepository
                .findByIdForUpdate(request.getRequestedSlotId())
                .orElseThrow(() -> new IllegalStateException(
                        "Reserved slot not found for request " + requestId
                ));

        if (slot.getStatus() != SlotStatus.RESERVED) {
            throw new IllegalStateException(
                    "Expected RESERVED slot for request " + requestId
            );
        }

        request.expire();

        slot.releaseReservation(
                slot.getStartTime().isAfter(Instant.now())
        );
    }

    @Transactional
    public void finalizeUnattendedAppointment(
            UUID appointmentId,
            Instant cutoff
    ) {
        Appointments appointment = appointmentsRepository
                .findByIdForUpdate(appointmentId)
                .orElse(null);

        if (appointment == null
                || appointment.getStatus() != AppointmentStatus.CONFIRMED
                || !appointment.getEndTime().isBefore(cutoff)) {
            return;
        }


        if (queueEntryRepository.existsByAppointmentId(appointmentId)) {
            return;
        }


        boolean pendingReschedule =
                requestRepository.existsByOriginalAppointmentIdAndStatusIn(
                        appointmentId,
                        java.util.List.of(
                                AppointmentRequestStatus.PENDING_APPROVAL,
                                AppointmentRequestStatus.ALTERNATIVE_PROPOSED
                        )
                );

        if (pendingReschedule) {
            return;
        }

        appointment.markNoShow();

        careAccessOutboxService.recordAccessChange(
                appointment,
                false
        );
    }
}
