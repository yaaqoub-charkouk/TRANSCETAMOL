
package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import trancetamol.appointment.entity.*;
import trancetamol.appointment.enums.*;
import trancetamol.appointment.repositories.*;

import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class QueueService {

    private final QueueSessionRepository sessionRepository;
    private final QueueEntryRepository entryRepository;
    private final AppointmentsRepository appointmentsRepository;
    private final DoctorSchedulePolicyRepository policyRepository;
    private final AppointmentSecurity appointmentSecurity;
    private final CareAccessOutboxService careAccessOutboxService;
    private final QueueCallOutboxRepository queueCallOutboxRepository;

    private static final List<QueueEntryStatus> ACTIVE_STATUSES =
            List.of(
                    QueueEntryStatus.CALLED,
                    QueueEntryStatus.START_PENDING,
                    QueueEntryStatus.IN_CONSULTATION
            );

    private static final List<QueueEntryStatus> UNRESOLVED_STATUSES =
            List.of(
                    QueueEntryStatus.SCHEDULED,
                    QueueEntryStatus.WAITING,
                    QueueEntryStatus.CALLED,
                    QueueEntryStatus.START_PENDING,
                    QueueEntryStatus.IN_CONSULTATION,
                    QueueEntryStatus.DEFERRED
            );

    private void requireStaffAccess(UUID doctorId) {
        var authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!appointmentSecurity.canManageDoctor(
                doctorId, authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Not authorized to manage this doctor's queue"
            );
        }
    }

    private QueueSession lockedSession(UUID sessionId) {
        return sessionRepository.findByIdForUpdate(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Queue session not found"
                ));
    }

    private QueueEntry findEntry(UUID entryId) {
        return entryRepository.findById(entryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Queue entry not found"
                ));
    }

    private QueueEntry lockedEntryInSession(
            UUID entryId,
            QueueSession session
    ) {
        QueueEntry entry = entryRepository.findByIdForUpdate(entryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Queue entry not found"
                ));

        if (!entry.getSessionId().equals(session.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Queue entry belongs to another session"
            );
        }

        return entry;
    }

    private void requireOpenSession(QueueSession session) {
        if (session.getStatus() != QueueSessionStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Queue is not open"
            );
        }
    }

    private boolean hasAnyStatus(
            UUID sessionId,
            Collection<QueueEntryStatus> statuses
    ) {
        for (QueueEntryStatus status : statuses) {
            if (entryRepository.existsBySessionIdAndStatus(
                    sessionId, status)) {
                return true;
            }
        }

        return false;
    }

    private Map<String, Object> entryResponse(QueueEntry entry) {
        Map<String, Object> response = new LinkedHashMap<>();

        response.put("id", entry.getId());
        response.put("sessionId", entry.getSessionId());
        response.put("appointmentId", entry.getAppointmentId());
        response.put("patientId", entry.getPatientId());
        response.put("position", entry.getPosition());
        response.put("status", entry.getStatus().name());

        return response;
    }

    @Transactional
    public ResponseEntity<Object> checkIn(UUID appointmentId) {

        Appointments initial = appointmentsRepository.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"
                ));

        requireStaffAccess(initial.getDoctorId());

        DoctorSchedulePolicy policy = policyRepository
                .findById(initial.getDoctorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Doctor schedule policy not found"
                ));

        ZoneId zone = ZoneId.of(policy.getTimeZone());

        LocalDate date = initial.getStartTime()
                .atZone(zone)
                .toLocalDate();

        sessionRepository.createIfAbsent(
                UUID.randomUUID(),
                initial.getDoctorId(),
                date
        );

        QueueSession session = sessionRepository
                .findByDoctorAndDateForUpdate(
                        initial.getDoctorId(), date
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Queue session not found"
                ));

        requireOpenSession(session);

        Appointments appointment = appointmentsRepository
                .findByIdForUpdate(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"
                ));

        if (!appointment.getDoctorId().equals(session.getDoctorId())
                || !appointment.getStartTime()
                .atZone(zone)
                .toLocalDate()
                .equals(session.getSessionDate())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment changed during check-in"
            );
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only confirmed appointments can check in"
            );
        }

        Instant now = Instant.now();

        Instant earliest = appointment.getStartTime()
                .minus(Duration.ofMinutes(30));

        Instant latest = appointment.getStartTime()
                .plus(Duration.ofMinutes(policy.getLateGraceMinutes()));

        if (!session.getSessionDate().equals(LocalDate.now(zone))
                || now.isBefore(earliest)
                || now.isAfter(latest)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Outside the permitted check-in window"
            );
        }

        if (entryRepository.findByAppointmentId(appointmentId).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Patient already checked in"
            );
        }

        int position = session.allocatePosition();

        QueueEntry entry = new QueueEntry(
                session.getId(),
                appointment.getId(),
                appointment.getPatientId(),
                position
        );

        entryRepository.save(entry);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(entryResponse(entry));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Object> getDoctorQueue(
            UUID doctorId,
            LocalDate date
    ) {
        requireStaffAccess(doctorId);

        QueueSession session = sessionRepository
                .findByDoctorIdAndSessionDate(doctorId, date)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Queue session not found"
                ));

        List<Map<String, Object>> entries = entryRepository
                .findBySessionIdOrderByPositionAsc(session.getId())
                .stream()
                .map(this::entryResponse)
                .toList();

        return ResponseEntity.ok(Map.of(
                "sessionId", session.getId(),
                "doctorId", doctorId,
                "sessionDate", date.toString(),
                "sessionStatus", session.getStatus().name(),
                "count", entries.size(),
                "entries", entries
        ));
    }


    @Transactional
    public ResponseEntity<Object> callNextPatient(UUID sessionId) {

        QueueSession session = lockedSession(sessionId);

        requireStaffAccess(session.getDoctorId());
        requireOpenSession(session);

        if (hasAnyStatus(sessionId, ACTIVE_STATUSES)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another patient is already being handled"
            );
        }

        QueueEntry next = entryRepository
                .findFirstBySessionIdAndStatusOrderByPositionAsc(
                        sessionId,
                        QueueEntryStatus.WAITING
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No waiting patients"
                ));

        next.call();

        // Save an event in the SAME database transaction.
        QueueCallOutbox event = new QueueCallOutbox(
                session,
                next
        );

        queueCallOutboxRepository.save(event);

        return ResponseEntity.ok(Map.of(
                "message", "Next patient called",
                "entry", entryResponse(next)
        ));
    }

    @Transactional
    public ResponseEntity<Object> markStartPending(UUID entryId) {

        QueueEntry initial = findEntry(entryId);
        QueueSession session = lockedSession(initial.getSessionId());

        requireStaffAccess(session.getDoctorId());
        requireOpenSession(session);

        QueueEntry entry = lockedEntryInSession(entryId, session);

        entry.markStartPending();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "queueEntryId", entry.getId(),
                "status", entry.getStatus().name()
        ));
    }

    @Transactional
    public ResponseEntity<Object> startConsultation(UUID entryId) {

        QueueEntry initial = findEntry(entryId);
        QueueSession session = lockedSession(initial.getSessionId());

        requireStaffAccess(session.getDoctorId());
        requireOpenSession(session);

        QueueEntry entry = lockedEntryInSession(entryId, session);

        if (entry.getAppointmentId() != null) {
            Appointments appointment = appointmentsRepository
                    .findByIdForUpdate(entry.getAppointmentId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Associated appointment not found"
                    ));

            if (!appointment.getDoctorId().equals(session.getDoctorId())
                    || !appointment.getPatientId().equals(entry.getPatientId())
                    || appointment.getStatus() != AppointmentStatus.CONFIRMED) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Associated appointment is not valid"
                );
            }
        }

        entry.startConsultation();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "queueEntryId", entry.getId(),
                "status", entry.getStatus().name()
        ));
    }

    @Transactional
    public ResponseEntity<Object> completeConsultation(UUID entryId) {

        QueueEntry initial = findEntry(entryId);
        QueueSession session = lockedSession(initial.getSessionId());

        requireStaffAccess(session.getDoctorId());

        QueueEntry entry = lockedEntryInSession(entryId, session);

        if (entry.getStatus() != QueueEntryStatus.IN_CONSULTATION) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Consultation is not in progress"
            );
        }

        if (entry.getAppointmentId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Queue entry has no associated appointment"
            );
        }

        Appointments appointment = appointmentsRepository
                .findByIdForUpdate(entry.getAppointmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Associated appointment not found"
                ));

        if (!appointment.getDoctorId().equals(session.getDoctorId())
                || !appointment.getPatientId().equals(entry.getPatientId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment does not match queue entry"
            );
        }

        appointment.complete();
        entry.complete();

        careAccessOutboxService.recordAccessChange(
                appointment,
                false
        );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "appointmentId", appointment.getId(),
                "appointmentStatus", appointment.getStatus().name(),
                "queueEntryId", entry.getId(),
                "queueStatus", entry.getStatus().name()
        ));
    }

    @Transactional
    public ResponseEntity<Object> markMissed(UUID entryId) {

        QueueEntry initial = findEntry(entryId);
        QueueSession session = lockedSession(initial.getSessionId());

        requireStaffAccess(session.getDoctorId());
        requireOpenSession(session);

        QueueEntry entry = lockedEntryInSession(entryId, session);

        if (entry.getStatus() != QueueEntryStatus.CALLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only called patients can miss their turn"
            );
        }

        entry.markMissed();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "queueEntryId", entry.getId(),
                "status", entry.getStatus().name()
        ));
    }

    @Transactional
    public ResponseEntity<Object> rejoinQueue(UUID entryId) {

        QueueEntry initial = findEntry(entryId);
        QueueSession session = lockedSession(initial.getSessionId());

        requireStaffAccess(session.getDoctorId());
        requireOpenSession(session);

        QueueEntry entry = lockedEntryInSession(entryId, session);

        if (entry.getStatus() != QueueEntryStatus.DEFERRED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only deferred patients can rejoin"
            );
        }

        if (entry.getAppointmentId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Queue entry has no associated appointment"
            );
        }

        Appointments appointment = appointmentsRepository
                .findByIdForUpdate(entry.getAppointmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Associated appointment not found"
                ));

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED
                || !appointment.getDoctorId().equals(session.getDoctorId())
                || !appointment.getPatientId().equals(entry.getPatientId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment is no longer valid"
            );
        }

        int newPosition = session.allocatePosition();

        entry.rejoin(newPosition);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "queueEntryId", entry.getId(),
                "newPosition", newPosition,
                "status", entry.getStatus().name()
        ));
    }

    @Transactional
    public ResponseEntity<Object> updateSessionStatus(
            UUID sessionId,
            QueueSessionStatus newStatus
    ) {

        QueueSession session = lockedSession(sessionId);
        requireStaffAccess(session.getDoctorId());

        if (newStatus == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Session status is required"
            );
        }

        if (session.getStatus() == QueueSessionStatus.CLOSED
                || session.getStatus() == QueueSessionStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Closed or cancelled queues cannot be reopened"
            );
        }

        if (newStatus == QueueSessionStatus.CLOSED
                || newStatus == QueueSessionStatus.CANCELLED) {

            if (hasAnyStatus(sessionId, UNRESOLVED_STATUSES)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Resolve active queue entries before ending session"
                );
            }
        }

        session.changeStatus(newStatus);

        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "status", session.getStatus().name()
        ));
    }
}
