package trancetamol.appointment.service;


import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import trancetamol.appointment.dto.request.*;
import trancetamol.appointment.dto.response.*;
import trancetamol.appointment.entity.*;
import trancetamol.appointment.enums.*;
import trancetamol.appointment.mapper.*;
import trancetamol.appointment.repositories.*;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
@AllArgsConstructor
public class AppointmentService {


    private final AvailabilityExceptionsRepository    availabilityExceptionsRepository;
    private final DoctorSchedulePolicyRepository      doctorSchedulePolicyRepository;
    private final WeeklyAvailabilityRepository        weeklyAvailabilityRepository;
    private final AppointmentRequestRepository        appointmentRequestRepository;
    private final AppointmentsRepository              appointmentsRepository;
    private final QueueEntryRepository                queueEntryRepository;
    private final SlotsRepository                     slotsRepository;

    private final AvailabilityExceptionsMapper    availabilityExceptionsMapper;
    private final DoctorSchedulePolicyMapper      doctorSchedulePolicyMapper;
    private final WeeklyAvailabilityMapper        weeklyAvailabilityMapper;
    private final AppointmentMapper               appointmentMapper;
    private final SlotsMapper                     slotsMapper;

    private final CareAccessOutboxService         careAccessOutboxService;
    private final SlotGenerationService           slotGenerationService;
    private final AppointmentSecurity             appointmentSecurity;
    private final UserServiceClient               userServiceClient;


    private DoctorSchedulePolicy            saveDoctorSchedulePolicy(UUID doctorId, DoctorSchedulePolicyRequest request){
        DoctorSchedulePolicy policy = doctorSchedulePolicyRepository
                .findById(doctorId)
                .orElseGet(() -> doctorSchedulePolicyMapper.toEntity(doctorId, request));

        policy.updatePolicy(
                request.timeZone(),
                request.slotDurationMinutes(),
                request.lateGraceMinutes()
        );

        return doctorSchedulePolicyRepository.save(policy);
    }

    private List<WeeklyAvailability>        saveWeeklyAvailability(UUID doctorId,
            List<WeeklyAvailabilityRequest> requests){

        weeklyAvailabilityRepository.deleteByDoctorId(doctorId);

        List<WeeklyAvailability> entities = requests.stream()
                .map(request -> weeklyAvailabilityMapper.toEntity(doctorId, request))
                .toList();

        return weeklyAvailabilityRepository.saveAll(entities);
    }

    private List<AvailabilityExceptions>    saveAvailabilityExceptions(UUID doctorId,
            List<AvailabilityExceptionsRequest> requests){

        availabilityExceptionsRepository.deleteByDoctorId(doctorId);

        List<AvailabilityExceptions> entities = requests
                .stream()
                .map(request -> availabilityExceptionsMapper
                        .toEntity(doctorId, request))
                .toList();

        return availabilityExceptionsRepository.saveAll(entities);
    }


    //ADTODO: Issue — Schedule updates can leave obsolete slots
    //Your configureSchedule() replaces weekly availability and exceptions,
    // then calls generateSlots(). Pasted markdown.md
    //But generating missing slots does not remove previously generated slots
    // that are now outside the doctor's working hours.
    //This must be resolved before schedule changes can safely coexist with
    // actual bookings.

    @Transactional
    public ResponseEntity<Object> configureSchedule(UUID doctorId, DoctorScheduleRequest request){

        DoctorSchedulePolicy            doctorSchedulePolicy =          saveDoctorSchedulePolicy(doctorId, request.policy());
        List<WeeklyAvailability>        weeklyAvailabilityList =        saveWeeklyAvailability(doctorId, request.weeklyAvailability());
        List<AvailabilityExceptions>    availabilityExceptionsList =    saveAvailabilityExceptions(doctorId, request.availabilityExceptions());

        int numberOfSlots = slotGenerationService.generateSlots(doctorId);

        return ResponseEntity.ok(Map.of(
                "message", "Doctor Schedule configured successfully",
                "number of slots", numberOfSlots,
                "success", true));

    }

    public ResponseEntity<Object> getConfiguredSchedule(UUID doctorId){


        if (doctorSchedulePolicyRepository.findByDoctorId(doctorId).isEmpty())
            return  ResponseEntity.notFound().build();

        if (weeklyAvailabilityRepository.findByDoctorId(doctorId).isEmpty())
            return  ResponseEntity.notFound().build();


        List<AvailabilityExceptionsResponse> availabilityExceptionsList = availabilityExceptionsRepository.
                        findByDoctorId(doctorId).stream().map(e -> availabilityExceptionsMapper.
                        toResponse(e)).toList();

        List<DoctorSchedulePolicyResponse> doctorSchedulePolicyList = doctorSchedulePolicyRepository.
                        findByDoctorId(doctorId).stream().map(e -> doctorSchedulePolicyMapper.
                        toResponse(e)).toList();

        List<WeeklyAvailabilityResponse> weeklyAvailabilityResponse = weeklyAvailabilityRepository.
                        findByDoctorId(doctorId).stream().map(e -> weeklyAvailabilityMapper.
                        toResponse(e)).toList();

        Map<String, Object> res = Map.of(
                "DoctorSchedulePolicy", doctorSchedulePolicyList,
                "WeeklyAvailability", weeklyAvailabilityResponse,
                "AvailabilityExceptions", availabilityExceptionsList
                );
        return ResponseEntity.ok(res);
    }

    public ResponseEntity<Object> getDoctorSlots(UUID doctorId) {

        if (!doctorSchedulePolicyRepository.existsById(doctorId)) {
            return ResponseEntity.notFound().build();
        }

        List<SlotsResponse> slots = slotsRepository
                .findByDoctorIdOrderByStartTimeAsc(doctorId)
                .stream()
                .map(slotsMapper::toResponse)
                .toList();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "numberOfSlots", slots.size(),
                "slots", slots
        ));
    }

    @Transactional
    public ResponseEntity<Object> bookAppointment(AppointmentRequest request) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }




        UUID authenticatedPatientId;

        try {
            authenticatedPatientId = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated patient"
            );
        }

        UUID patientId = authenticatedPatientId;

        if (request.childId() != null) {
            userServiceClient.requireApprovedParentChild(
                    authenticatedPatientId,
                    request.childId(),
                    jwt.getTokenValue()
            );

            patientId = request.childId();
        }


        Slots slot = slotsRepository
                .findByIdForUpdate(request.slotId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Slot not found"
                ));

        Instant now = Instant.now();


        if (!slot.getStartTime().isAfter(now)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot book a past slot"
            );
        }

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Slot is not available"
            );
        }

        DoctorSchedulePolicy policy = doctorSchedulePolicyRepository
                .findById(slot.getDoctorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Doctor schedule policy not found"
                ));

        boolean alreadyBooked =
                appointmentsRepository.existsBySlotIdAndStatus(
                        slot.getId(),
                                AppointmentStatus.CONFIRMED
                );

        if (alreadyBooked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Slot already has an active appointment"
            );
        }


        if (policy.getBookingMode() == BookingMode.AUTO_CONFIRM) {

            slot.markReserved();
            slot.markBooked();

            Appointments appointment = new Appointments(
                    slot.getId(),
                    slot.getDoctorId(),
                    patientId,
                    slot.getStartTime(),
                    slot.getEndTime(),
                    request.mode()
            );

            Appointments saved = appointmentsRepository.save(appointment);
            careAccessOutboxService.recordAccessChange(saved, true);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of(
                            "success", true,
                            "appointmentId", saved.getId(),
                            "status", saved.getStatus().name(),
                            "mode", saved.getMode().name(),
                            "message", "Appointment confirmed"
                    )
            );
        }

        if (policy.getBookingMode()
                != BookingMode.SECRETARY_APPROVAL_REQUIRED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unsupported doctor booking mode"
            );
        }


        if (policy.getApprovalHoldMinutes() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid approval hold policy"
            );
        }

        Instant expiresAt = now.plus(
                Duration.ofMinutes(policy.getApprovalHoldMinutes())
        );

        slot.markReserved();

        AppointmentRequestEntity appointmentRequest =
                new AppointmentRequestEntity(
                        slot.getDoctorId(),
                        patientId,
                        slot,
                        request.mode(),
                        expiresAt
                );

        AppointmentRequestEntity saved =
                appointmentRequestRepository.save(appointmentRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "success", true,
                        "requestId", saved.getId(),
                        "status", saved.getStatus().name(),
                        "type", saved.getType().name(),
                        "expiresAt", saved.getExpiresAt().toString(),
                        "message", "Appointment request submitted"
                )
        );
    }


    @Transactional(readOnly = true)
    public ResponseEntity<Object> getPendingAppointments(UUID doctorId) {

        List<AppointmentRequestEntity> requests =
                appointmentRequestRepository
                        .findByDoctorIdAndStatusInOrderByExpiresAtAsc(
                                doctorId,
                                List.of(
                                        AppointmentRequestStatus.PENDING_APPROVAL,
                                        AppointmentRequestStatus.ALTERNATIVE_PROPOSED
                                )
                        );

        List<PendingAppointmentRequestResponse> response =
                requests.stream()
                        .map(request -> new PendingAppointmentRequestResponse(
                                request.getId(),
                                request.getDoctorId(),
                                request.getPatientId(),
                                request.getType(),
                                request.getStatus(),
                                request.getRequestedSlotId(),
                                request.getRequestedStart(),
                                request.getRequestedEnd(),
                                request.getMode(),
                                request.getAlternativeSlotId(),
                                request.getAlternativeStart(),
                                request.getAlternativeEnd(),
                                request.getExpiresAt(),
                                request.getOriginalAppointmentId()
                        ))
                        .toList();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "doctorId", doctorId,
                "count", response.size(),
                "requests", response
        ));
    }



    @Transactional
    public ResponseEntity<Object> confirmAppointment(UUID requestId) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        AppointmentRequestEntity request =
                appointmentRequestRepository.findByIdForUpdate(requestId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Appointment request not found"
                        ));

        if (!appointmentSecurity.canManageDoctor(
                request.getDoctorId(), auth)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Not authorized to approve this request"
            );
        }

        if (request.getStatus()
                != AppointmentRequestStatus.PENDING_APPROVAL
                || !request.getExpiresAt().isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request is not pending or has expired"
            );
        }

        Appointments original = null;

        if (request.getType() == AppointmentRequestType.RESCHEDULE) {
            if (request.getOriginalAppointmentId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Missing original appointment"
                );
            }

            original = appointmentsRepository
                    .findByIdForUpdate(request.getOriginalAppointmentId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Original appointment not found"
                    ));

            if (original.getStatus() != AppointmentStatus.CONFIRMED
                    || !original.getDoctorId().equals(request.getDoctorId())
                    || !original.getPatientId().equals(request.getPatientId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Original appointment is not valid"
                );
            }
        } else if (request.getType() != AppointmentRequestType.CREATE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unsupported request type"
            );
        }

        UUID newSlotId = request.getRequestedSlotId();

        Map<UUID, Slots> lockedSlots =
                new HashMap<>();

        List<UUID> ids = new ArrayList<>();
        ids.add(newSlotId);

        if (original != null) {
            ids.add(original.getSlotId());
        }

        ids.stream()
                .distinct()
                .sorted()
                .forEach(id -> lockedSlots.put(
                        id,
                        slotsRepository.findByIdForUpdate(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Slot not found"
                                ))
                ));

        Slots newSlot = lockedSlots.get(newSlotId);

        if (newSlot.getStatus() != SlotStatus.RESERVED
                || !newSlot.getDoctorId().equals(request.getDoctorId())
                || !newSlot.getStartTime().equals(request.getRequestedStart())
                || !newSlot.getEndTime().equals(request.getRequestedEnd())
                || !newSlot.getStartTime().isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Requested slot is no longer valid"
            );
        }

        request.approve();

        if (original != null) {
            Slots oldSlot = lockedSlots.get(original.getSlotId());

            if (oldSlot.getStatus() != SlotStatus.BOOKED) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Original appointment slot is not booked"
                );
            }

            if (oldSlot.getId().equals(newSlot.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Replacement slot must be different"
                );
            }

            original.markRescheduled();
            oldSlot.releaseAfterCancellation(
                    oldSlot.getStartTime().isAfter(Instant.now())
            );
            careAccessOutboxService.recordAccessChange(original, false);
        }

        newSlot.markBooked();

        Appointments appointment = new Appointments(
                newSlot.getId(),
                request.getDoctorId(),
                request.getPatientId(),
                request.getRequestedStart(),
                request.getRequestedEnd(),
                request.getMode()
        );

        Appointments saved = appointmentsRepository.save(appointment);
        careAccessOutboxService.recordAccessChange(saved, true);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "success", true,
                        "requestId", requestId,
                        "appointmentId", saved.getId(),
                        "status", saved.getStatus().name(),
                        "message", "Appointment request approved"
                )
        );
    }


    @Transactional
    public ResponseEntity<Object> rejectAppointment(UUID requestId) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        AppointmentRequestEntity request =
                appointmentRequestRepository.findByIdForUpdate(requestId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Appointment request not found"
                        ));

        if (!appointmentSecurity.canManageDoctor(
                request.getDoctorId(), auth)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Not authorized to reject this request"
            );
        }

        if (request.getStatus()
                != AppointmentRequestStatus.PENDING_APPROVAL
                && request.getStatus()
                != AppointmentRequestStatus.ALTERNATIVE_PROPOSED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request cannot be rejected"
            );
        }

        Slots slot = slotsRepository
                .findByIdForUpdate(request.getRequestedSlotId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Reserved slot not found"
                ));

        if (slot.getStatus() != SlotStatus.RESERVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Requested slot is not reserved"
            );
        }

        request.reject();

        slot.releaseReservation(
                slot.getStartTime().isAfter(Instant.now())
        );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "requestId", requestId,
                "status", request.getStatus().name(),
                "message", "Appointment request rejected"
        ));
    }



    @Transactional(readOnly = true)
    public ResponseEntity<Object> getMyAppointments(UUID childId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        UUID authenticatedPatientId;

        try {
            authenticatedPatientId = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated patient"
            );
        }

        UUID patientId = authenticatedPatientId;

        if (childId != null) {
            userServiceClient.requireApprovedParentChild(
                    authenticatedPatientId,
                    childId,
                    jwt.getTokenValue()
            );

            patientId = childId;
        }

        List<Appointments> appointments =
                appointmentsRepository.findByPatientId(patientId);

        List<AppointmentsResponse> response = appointments.stream()
                .map(appointmentMapper::toAppointmentResponse)
                .sorted(Comparator.comparing(
                        AppointmentsResponse::startsAt
                ))
                .toList();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "count", response.size(),
                "appointments", response
        ));
    }


    @Transactional
    public ResponseEntity<Object> getDoctorAppointments(UUID doctorId) {


        List<Appointments> appointments =
                appointmentsRepository.findByDoctorId(doctorId);

        List<AppointmentsResponse> response = appointments.stream()
                .map(appointmentMapper::toAppointmentResponse)
                .sorted(Comparator.comparing(AppointmentsResponse::startsAt))
                .toList();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "doctorId", doctorId,
                "count", response.size(),
                "appointments", response
        ));
    }


    @Transactional
    public ResponseEntity<Object> cancelAppointment(UUID appointmentId) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        Appointments appointment =
                appointmentsRepository.findByIdForUpdate(appointmentId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Appointment not found"
                        ));

        CancellationReason reason =
                appointmentSecurity.authorizeCancellation(
                        appointment, auth
                );

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only confirmed appointments can be cancelled"
            );
        }

        boolean hasPendingReschedule =
                appointmentRequestRepository
                        .existsByOriginalAppointmentIdAndStatusIn(
                                appointmentId,
                                List.of(
                                        AppointmentRequestStatus.PENDING_APPROVAL,
                                        AppointmentRequestStatus.ALTERNATIVE_PROPOSED
                                )
                        );

        if (hasPendingReschedule) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Resolve the pending reschedule request before cancelling"
            );
        }

        Slots slot = slotsRepository
                .findByIdForUpdate(appointment.getSlotId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment slot not found"
                ));

        if (slot.getStatus() != SlotStatus.BOOKED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment slot is not booked"
            );
        }

        appointment.cancel(reason);
        careAccessOutboxService.recordAccessChange(appointment,false);

        slot.releaseAfterCancellation(
                slot.getStartTime().isAfter(Instant.now())
        );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "appointmentId", appointmentId,
                "status", appointment.getStatus().name(),
                "message", "Appointment cancelled"
        ));
    }


    @Transactional
    public ResponseEntity<Object> rescheduleAppointment(
            UUID appointmentId,
            RescheduleAppointmentRequest body
    ) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        Appointments appointment =
                appointmentsRepository.findByIdForUpdate(appointmentId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Appointment not found"
                        ));

        if (auth == null
                || !(auth.getPrincipal() instanceof Jwt jwt)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        UUID callerId;

        try {
            callerId = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated user"
            );
        }

        
        if (!appointmentSecurity.canRescheduleAppointment(
                appointment,
                auth
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Not authorized to reschedule this appointment"
            );
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only confirmed appointments can be rescheduled"
            );
        }

        if (!appointment.getStartTime().isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment has already started"
            );
        }

        if (appointment.getSlotId().equals(body.newSlotId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New slot must be different"
            );
        }

        boolean pending =
                appointmentRequestRepository
                        .existsByOriginalAppointmentIdAndStatusIn(
                                appointmentId,
                                List.of(
                                        AppointmentRequestStatus.PENDING_APPROVAL,
                                        AppointmentRequestStatus.ALTERNATIVE_PROPOSED
                                )
                        );

        if (pending) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A reschedule request already exists"
            );
        }

        Slots newSlot = slotsRepository
                .findByIdForUpdate(body.newSlotId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "New slot not found"
                ));

        if (!appointment.getDoctorId().equals(newSlot.getDoctorId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot reschedule with another doctor"
            );
        }

        if (!newSlot.getStartTime().isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "New slot is in the past"
            );
        }

        if (newSlot.getStatus() != SlotStatus.AVAILABLE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "New slot is not available"
            );
        }

        DoctorSchedulePolicy policy =
                doctorSchedulePolicyRepository
                        .findById(appointment.getDoctorId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Doctor schedule policy not found"
                        ));


        Instant expiresAt = Instant.now().plus(Duration.ofHours(1));

        if (!expiresAt.isBefore(newSlot.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "The selected slot is too close to start time"
            );
        }

        newSlot.markReserved();

        AppointmentRequestEntity request =
                AppointmentRequestEntity.forReschedule(
                        appointment,
                        newSlot,
                        expiresAt
                );

        AppointmentRequestEntity saved =
                appointmentRequestRepository.save(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "success", true,
                        "requestId", saved.getId(),
                        "originalAppointmentId", appointmentId,
                        "type", saved.getType().name(),
                        "status", saved.getStatus().name(),
                        "expiresAt", saved.getExpiresAt().toString(),
                        "message", "Reschedule request submitted"
                )
        );
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Object> getAvailableDoctorSlots(
            UUID doctorId,
            LocalDate from,
            LocalDate to
    ) {

        if (from.isAfter(to)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "'from' cannot be after 'to'"
            );
        }


        DoctorSchedulePolicy policy = doctorSchedulePolicyRepository
                .findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Doctor schedule policy not found"
                ));


        ZoneId zone = ZoneId.of(policy.getTimeZone());


        Instant fromInstant = from.atStartOfDay(zone).toInstant();

        Instant toExclusive = to.plusDays(1)
                .atStartOfDay(zone)
                .toInstant();


        List<SlotsResponse> slots = slotsRepository
                .findAvailableSlots(
                        doctorId,
                        SlotStatus.AVAILABLE,
                        fromInstant,
                        toExclusive,
                        Instant.now()
                )
                .stream()
                .map(slotsMapper::toResponse)
                .toList();


        return ResponseEntity.ok(Map.of(
                "success", true,
                "doctorId", doctorId,
                "from", from.toString(),
                "to", to.toString(),
                "timeZone", zone.getId(),
                "count", slots.size(),
                "slots", slots
        ));
    }

    @Transactional
    public ResponseEntity<Object> updateAttendanceIntent(
            UUID appointmentId,
            AttendanceIntentRequest request
    ) {

        Appointments appointment = appointmentsRepository
                .findByIdForUpdate(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"
                ));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!appointmentSecurity.isAppointmentPatient(
                appointment,
                authentication
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Not authorized to update this appointment's attendance"
            );
        }

        appointment.updateAttendanceIntent(
                request.attendanceIntent()
        );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Attendance intent updated successfully",
                "appointmentId", appointment.getId(),
                "appointmentStatus", appointment.getStatus().name(),
                "attendanceIntent", appointment.getAttendanceIntent().name(),
                "attendanceRespondedAt",
                appointment.getAttendanceRespondedAt().toString()
        ));
    }




}
