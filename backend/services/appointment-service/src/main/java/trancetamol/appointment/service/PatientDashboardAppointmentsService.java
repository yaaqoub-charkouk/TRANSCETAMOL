package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import trancetamol.appointment.dto.dashboard.*;
import trancetamol.appointment.entity.*;
import trancetamol.appointment.enums.*;
import trancetamol.appointment.repositories.*;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class PatientDashboardAppointmentsService {

    private final AppointmentsRepository appointmentsRepository;
    private final AppointmentRequestRepository requestRepository;
    private final DoctorSchedulePolicyRepository policyRepository;

    @Transactional(readOnly = true)
    public DashboardAppointmentsResponse getAppointments(UUID patientId) {

        Instant now = Instant.now();

        Pageable firstThree = PageRequest.of(0, 3);

        List<AppointmentRequestStatus> pendingStatuses = List.of(
                AppointmentRequestStatus.PENDING_APPROVAL,
                AppointmentRequestStatus.ALTERNATIVE_PROPOSED
        );

        long upcomingCount =
                appointmentsRepository
                        .countByPatientIdAndStatusAndStartTimeAfter(
                                patientId,
                                AppointmentStatus.CONFIRMED,
                                now
                        );

        List<Appointments> upcoming =
                appointmentsRepository
                        .findByPatientIdAndStatusAndStartTimeAfterOrderByStartTimeAsc(
                                patientId,
                                AppointmentStatus.CONFIRMED,
                                now,
                                firstThree
                        );

        long pendingCount =
                requestRepository.countByPatientIdAndStatusIn(
                        patientId,
                        pendingStatuses
                );

        List<AppointmentRequestEntity> pending =
                requestRepository
                        .findByPatientIdAndStatusInOrderByExpiresAtAsc(
                                patientId,
                                pendingStatuses,
                                firstThree
                        );

        Set<UUID> doctorIds = Stream.concat(
                upcoming.stream().map(Appointments::getDoctorId),
                pending.stream().map(AppointmentRequestEntity::getDoctorId)
        ).collect(Collectors.toSet());

        Map<UUID, ZoneId> doctorZones = policyRepository
                .findAllById(doctorIds)
                .stream()
                .collect(Collectors.toMap(
                        DoctorSchedulePolicy::getDoctorId,
                        policy -> ZoneId.of(policy.getTimeZone())
                ));

        List<DashboardUpcomingAppointmentResponse> upcomingResponse =
                upcoming.stream()
                        .map(a -> {
                            ZoneId zone = requiredZone(
                                    doctorZones, a.getDoctorId()
                            );

                            return new DashboardUpcomingAppointmentResponse(
                                    a.getId(),
                                    a.getDoctorId(),
                                    local(a.getStartTime(), zone),
                                    local(a.getEndTime(), zone),
                                    a.getMode(),
                                    a.getStatus()
                            );
                        })
                        .toList();

        List<DashboardPendingRequestResponse> pendingResponse =
                pending.stream()
                        .map(r -> {
                            ZoneId zone = requiredZone(
                                    doctorZones, r.getDoctorId()
                            );

                            DashboardSlotResponse requestedSlot =
                                    new DashboardSlotResponse(
                                            local(r.getRequestedStart(), zone),
                                            local(r.getRequestedEnd(), zone),
                                            r.getMode()
                                    );

                            DashboardSlotResponse alternativeSlot =
                                    r.getAlternativeStart() == null
                                            || r.getAlternativeEnd() == null
                                            ? null
                                            : new DashboardSlotResponse(
                                            local(r.getAlternativeStart(), zone),
                                            local(r.getAlternativeEnd(), zone),
                                            r.getMode()
                                    );

                            return new DashboardPendingRequestResponse(
                                    r.getId(),
                                    r.getType(),
                                    r.getDoctorId(),
                                    r.getStatus(),
                                    requestedSlot,
                                    alternativeSlot,
                                    local(r.getExpiresAt(), zone),
                                    r.getOriginalAppointmentId()
                            );
                        })
                        .toList();

        return new DashboardAppointmentsResponse(
                upcomingCount,
                upcomingResponse,
                pendingCount,
                pendingResponse
        );
    }

    private ZoneId requiredZone(
            Map<UUID, ZoneId> doctorZones,
            UUID doctorId
    ) {
        ZoneId zone = doctorZones.get(doctorId);

        if (zone == null) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Doctor timezone not configured"
            );
        }

        return zone;
    }

    private LocalDateTime local(Instant instant, ZoneId zone) {
        return LocalDateTime.ofInstant(instant, zone);
    }
}