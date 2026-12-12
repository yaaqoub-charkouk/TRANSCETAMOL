package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import trancetamol.appointment.dto.dashboard.*;
import trancetamol.appointment.entity.*;
import trancetamol.appointment.repositories.*;



import java.time.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientDashboardQueueService {

    private static final Set<String> TERMINAL = Set.of(
            "COMPLETED", "CANCELLED", "NO_SHOW", "REMOVED"
    );

    private final QueueEntryRepository entryRepository;
    private final QueueSessionRepository sessionRepository;
    private final DoctorSchedulePolicyRepository policyRepository;

    @Transactional(readOnly = true)
    public DashboardQueueResponse getQueue(UUID patientId) {

        Instant now = Instant.now();

        List<QueueEntry> entries =
                entryRepository.findByPatientId(patientId);

        if (entries.isEmpty()) {
            return new DashboardQueueResponse(List.of());
        }

        Set<UUID> sessionIds = entries.stream()
                .map(QueueEntry::getSessionId)
                .collect(Collectors.toSet());

        Map<UUID, QueueSession> sessions =
                sessionRepository.findAllById(sessionIds)
                        .stream()
                        .collect(Collectors.toMap(
                                QueueSession::getId,
                                Function.identity()
                        ));

        Set<UUID> doctorIds = sessions.values().stream()
                .map(QueueSession::getDoctorId)
                .collect(Collectors.toSet());

        Map<UUID, DoctorSchedulePolicy> policies =
                policyRepository.findAllById(doctorIds)
                        .stream()
                        .collect(Collectors.toMap(
                                DoctorSchedulePolicy::getDoctorId,
                                Function.identity()
                        ));

        List<DashboardQueueEntryResponse> response =
                new ArrayList<>();

        for (QueueEntry entry : entries) {

            if (TERMINAL.contains(entry.getStatus().name())) {
                continue;
            }

            QueueSession session = sessions.get(entry.getSessionId());

            if (session == null) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Queue session not found for entry"
                );
            }

            DoctorSchedulePolicy policy =
                    policies.get(session.getDoctorId());

            if (policy == null) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Doctor schedule policy not found"
                );
            }

            ZoneId zone = ZoneId.of(policy.getTimeZone());

            LocalDate today = LocalDate.ofInstant(now, zone);

            if (!session.getSessionDate().equals(today)) {
                continue;
            }

            if (entry.getUpdatedAt() == null) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Queue entry update timestamp missing"
                );
            }

            response.add(new DashboardQueueEntryResponse(
                    entry.getId(),
                    entry.getAppointmentId(),
                    session.getDoctorId(),
                    session.getStatus(),
                    entry.getStatus(),
                    null,
                    null,
                    null,
                    LocalDateTime.ofInstant(
                            entry.getUpdatedAt(), zone
                    )
            ));
        }

        return new DashboardQueueResponse(response);
    }


}