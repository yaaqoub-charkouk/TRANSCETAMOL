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

    private void requireStaffAccess(UUID doctorId) {
        var authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!appointmentSecurity.canManageDoctor(
                doctorId, authentication
        )) {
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

    private Map<String, Object> entryResponse(QueueEntry entry) {
        return Map.of(
                "id", entry.getId(),
                "sessionId", entry.getSessionId(),
                "appointmentId", entry.getAppointmentId(),
                "patientId", entry.getPatientId(),
                "position", entry.getPosition(),
                "status", entry.getStatus().name()
        );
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
                .atZone(zone).toLocalDate();

        sessionRepository.createIfAbsent(
                UUID.randomUUID(),
                initial.getDoctorId(),
                date
        );

        QueueSession session = sessionRepository
                .findByDoctorAndDateForUpdate(
                        initial.getDoctorId(), date
                )
                .orElseThrow();

        if (session.getStatus() != QueueSessionStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Queue is not open"
            );
        }

        Appointments appointment = appointmentsRepository
                .findByIdForUpdate(appointmentId)
                .orElseThrow();

        if (!appointment.getDoctorId().equals(session.getDoctorId())
                || !appointment.getStartTime()
                .atZone(zone).toLocalDate()
                .equals(session.getSessionDate())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment changed during check-in"
            );
        }

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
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

        return ResponseEntity.status(HttpStatus.CREATED).body(
                entryResponse(entry)
        );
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

        if (session.getStatus() != QueueSessionStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Queue is not open"
            );
        }

        if (entryRepository.existsBySessionIdAndStatus(
                sessionId, QueueEntryStatus.IN_PROGRESS)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another consultation is already in progress"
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

        next.start();

        return ResponseEntity.ok(Map.of(
                "message", "Next patient called",
                "entry", entryResponse(next)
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

    @Transactional
    public ResponseEntity<Object> completeConsultation(UUID entryId) {


        QueueEntry initial = findEntry(entryId);

        QueueSession session = lockedSession(initial.getSessionId());
        requireStaffAccess(session.getDoctorId());

        QueueEntry entry = lockedEntryInSession(entryId, session);

        if (entry.getStatus() != QueueEntryStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Consultation is not in progress"
            );
        }

        Appointments appointment = appointmentsRepository
                .findByIdForUpdate(entry.getAppointmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Associated appointment not found"
                ));

        appointment.complete();
        entry.complete();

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

        if (session.getStatus() != QueueSessionStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Queue is not open"
            );
        }

        QueueEntry entry = lockedEntryInSession(entryId, session);

        if (entry.getStatus() != QueueEntryStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only the called patient can miss their turn"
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

        if (session.getStatus() != QueueSessionStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Queue is not open"
            );
        }

        QueueEntry entry = lockedEntryInSession(entryId, session);

        if (entry.getStatus() != QueueEntryStatus.MISSED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only missed patients can rejoin"
            );
        }

        Appointments appointment = appointmentsRepository
                .findByIdForUpdate(entry.getAppointmentId())
                .orElseThrow();

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment is no longer booked"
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

        if (session.getStatus() == QueueSessionStatus.CLOSED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Closed queues cannot be reopened"
            );
        }

        if (newStatus == QueueSessionStatus.CLOSED) {

            boolean hasWaiting = entryRepository.existsBySessionIdAndStatus(
                    sessionId, QueueEntryStatus.WAITING
            );

            boolean hasActive = entryRepository.existsBySessionIdAndStatus(
                    sessionId, QueueEntryStatus.IN_PROGRESS
            );

            if (hasWaiting || hasActive) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Resolve waiting and active patients before closing"
                );
            }
        }

        session.changeStatus(newStatus);

        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "status", session.getStatus().name()
        ));
    }



    // Queue operations below
}