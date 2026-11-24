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
import trancetamol.appointment.enums.AppointmentStatus;
import trancetamol.appointment.enums.AttendanceIntent;
import trancetamol.appointment.enums.CancellationReason;
import trancetamol.appointment.enums.SlotStatus;
import trancetamol.appointment.mapper.*;
import trancetamol.appointment.repositories.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AppointmentService {


    private final AvailabilityExceptionsRepository    availabilityExceptionsRepository;
    private final DoctorSchedulePolicyRepository      doctorSchedulePolicyRepository;
    private final WeeklyAvailabilityRepository        weeklyAvailabilityRepository;
    private final AppointmentsRepository              appointmentsRepository;
    private final QueueEntryRepository                queueEntryRepository;
    private final SlotsRepository                     slotsRepository;

    private final AvailabilityExceptionsMapper    availabilityExceptionsMapper;
    private final DoctorSchedulePolicyMapper      doctorSchedulePolicyMapper;
    private final WeeklyAvailabilityMapper        weeklyAvailabilityMapper;
    private final AppointmentMapper               appointmentMapper;
    private final SlotsMapper                     slotsMapper;

    private final SlotGenerationService           slotGenerationService;
    private final AppointmentSecurity             appointmentSecurity;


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
        List<AvailabilityExceptions>    availabilityExceptionsList =    saveAvailabilityExceptions(doctorId, request.exceptions());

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

        UUID patientId = UUID.fromString(jwt.getSubject());

        Slots slot = slotsRepository.findByIdForUpdate(request.slotId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Slot not found"
                ));

        if (!slot.getStartTime().isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot book a past slot"
            );
        }

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Slot is already booked or blocked"
            );
        }

        boolean alreadyReserved =
                appointmentsRepository.existsBySlotIdAndStatusIn(
                        slot.getId(),
                        List.of(
                                AppointmentStatus.PENDING,
                                AppointmentStatus.BOOKED
                        )
                );

        if (alreadyReserved) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Slot already has an active appointment"
            );
        }

        Appointments appointment = new Appointments(
                slot.getId(),
                slot.getDoctorId(),
                patientId,
                slot.getStartTime(),
                slot.getEndTime(),
                AppointmentStatus.PENDING,
                null
        );

        slot.markReserved();

        Appointments saved = appointmentsRepository.save(appointment);

        AppointmentsResponse response = new AppointmentsResponse(
                saved.getId(),
                saved.getDoctorId(),
                saved.getPatientId(),
                saved.getSlotId(),
                saved.getStartTime(),
                saved.getEndTime(),
                saved.getStatus(),
                AttendanceIntent.UNKNOWN,
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    public ResponseEntity<Object> getPendingAppointments(UUID doctorId) {

        List<Appointments> appointments =
                appointmentsRepository.findByDoctorIdAndStatus(
                        doctorId,
                        AppointmentStatus.PENDING
                );

        List<AppointmentsResponse> response = appointments.stream()
                .map(appointment -> new AppointmentsResponse(
                        appointment.getId(),
                        appointment.getDoctorId(),
                        appointment.getPatientId(),
                        appointment.getSlotId(),
                        appointment.getStartTime(),
                        appointment.getEndTime(),
                        appointment.getStatus(),
                        appointment.getAttendanceIntent(),
                        appointment.getAttendanceRespondedAt()
                ))
                .toList();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "doctorId", doctorId,
                "count", response.size(),
                "appointments", response
        ));
    }


    @Transactional
    public ResponseEntity<Object> confirmAppointment(UUID appointmentId) {

        Appointments appointment = appointmentsRepository
                .findByIdForUpdate(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"
                ));
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!appointmentSecurity.canManageDoctor(
                appointment.getDoctorId(),
                authentication
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Not authorized to manage this appointment"
            );
        }


        Slots slot = slotsRepository
                .findByIdForUpdate(appointment.getSlotId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Associated slot not found"
                ));

        if (!slot.getStartTime().isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot confirm an appointment in the past"
            );
        }

        appointment.confirm();
        slot.markBooked();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Appointment confirmed successfully",
                "appointmentId", appointment.getId(),
                "slotId", slot.getId(),
                "status", appointment.getStatus().name()
        ));
    }

    @Transactional
    public ResponseEntity<Object> rejectAppointment(UUID appointmentId) {

        Appointments appointment = appointmentsRepository
                .findByIdForUpdate(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"
                ));


        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!appointmentSecurity.canManageDoctor(
                appointment.getDoctorId(),
                authentication
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Not authorized to manage this appointment"
            );
        }


        Slots slot = slotsRepository
                .findByIdForUpdate(appointment.getSlotId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Associated slot not found"
                ));


        boolean stillAvailable =
                slot.getStartTime().isAfter(Instant.now());
//                && scheduleReconciliationService.isSlotValid(slot);

        CancellationReason reason =
                appointmentSecurity.getRejectionReason(authentication);

        appointment.reject(reason);
        slot.releaseReservation(stillAvailable);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Appointment rejected successfully",
                "appointmentId", appointment.getId(),
                "appointmentStatus", appointment.getStatus().name(),
                "slotStatus", slot.getStatus().name()
        ));
    }


    @Transactional
    public ResponseEntity<Object> getMyAppointments() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        UUID patientId = UUID.fromString(jwt.getSubject());

        List<Appointments> appointments =
                appointmentsRepository.findByPatientId(patientId);
//ADTODO WHAT IS METHODREFERENCE
        List<AppointmentsResponse> response = appointments.stream()
                .map(appointmentMapper::toAppointmentResponse)
                .sorted(Comparator.comparing(AppointmentsResponse::startsAt))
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

        Appointments appointment = appointmentsRepository
                .findByIdForUpdate(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"
                ));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        CancellationReason reason =
                appointmentSecurity.authorizeCancellation(
                        appointment,
                        authentication
                );

        if (queueEntryRepository.existsByAppointmentId(appointmentId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment has already entered the clinic queue"
            );
        }

        if (appointment.getStatus() != AppointmentStatus.PENDING
                && appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending or booked appointments can be cancelled"
            );
        }

        Slots slot = slotsRepository
                .findByIdForUpdate(appointment.getSlotId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Associated slot not found"
                ));

        if ((appointment.getStatus() == AppointmentStatus.PENDING
                && slot.getStatus() != SlotStatus.RESERVED)
                || (appointment.getStatus() == AppointmentStatus.BOOKED
                && slot.getStatus() != SlotStatus.BOOKED)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment and slot statuses are inconsistent"
            );
        }

        boolean stillAvailable =
                slot.getStartTime().isAfter(Instant.now());

        appointment.cancel(reason);
        slot.releaseAfterCancellation(stillAvailable);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Appointment cancelled successfully",
                "appointmentId", appointment.getId(),
                "appointmentStatus", appointment.getStatus().name(),
                "slotStatus", slot.getStatus().name(),
                "reason", appointment.getReason().name()
        ));
    }

    @Transactional
    public ResponseEntity<Object> rescheduleAppointment(UUID appointmentId,
            RescheduleAppointmentRequest request) {

        Appointments appointment = appointmentsRepository
                .findByIdForUpdate(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"
                ));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!appointmentSecurity.canRescheduleAppointment(
                appointment,
                authentication
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Not authorized to reschedule this appointment"
            );
        }

        if (queueEntryRepository.existsByAppointmentId(appointmentId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment has already entered the clinic queue"
            );
        }

        if (appointment.getStatus() != AppointmentStatus.PENDING
                && appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending or booked appointments can be rescheduled"
            );
        }

        UUID oldSlotId = appointment.getSlotId();
        UUID newSlotId = request.newSlotId();

        if (oldSlotId.equals(newSlotId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "New slot must be different from current slot"
            );
        }

        UUID firstId = oldSlotId.compareTo(newSlotId) < 0
                ? oldSlotId : newSlotId;

        UUID secondId = oldSlotId.compareTo(newSlotId) < 0
                ? newSlotId : oldSlotId;

        Slots firstSlot = slotsRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Slot not found"
                ));

        Slots secondSlot = slotsRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Slot not found"
                ));

        Slots oldSlot = firstId.equals(oldSlotId)
                ? firstSlot : secondSlot;

        Slots newSlot = firstId.equals(newSlotId)
                ? firstSlot : secondSlot;


        if (!appointment.getDoctorId().equals(oldSlot.getDoctorId())
                || !appointment.getDoctorId().equals(newSlot.getDoctorId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Slots must belong to the appointment's doctor"
            );
        }

        if ((appointment.getStatus() == AppointmentStatus.PENDING
                && oldSlot.getStatus() != SlotStatus.RESERVED)
                || (appointment.getStatus() == AppointmentStatus.BOOKED
                && oldSlot.getStatus() != SlotStatus.BOOKED)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment and old slot statuses are inconsistent"
            );
        }

        if (newSlot.getStatus() != SlotStatus.AVAILABLE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "New slot is not available"
            );
        }

        Instant now = Instant.now();

        if (!newSlot.getStartTime().isAfter(now)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot reschedule to a past slot"
            );
        }

        boolean alreadyReserved =
                appointmentsRepository.existsBySlotIdAndStatusIn(
                        newSlotId,
                        List.of(
                                AppointmentStatus.PENDING,
                                AppointmentStatus.BOOKED
                        )
                );

        if (alreadyReserved) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "New slot already has an active appointment"
            );
        }

        boolean oldSlotStillAvailable =
                oldSlot.getStartTime().isAfter(now);

        oldSlot.releaseAfterCancellation(oldSlotStillAvailable);

        newSlot.markReserved();

        appointment.reschedule(newSlot);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Appointment rescheduled successfully",
                "appointmentId", appointment.getId(),
                "oldSlotId", oldSlotId,
                "newSlotId", newSlotId,
                "startTime", appointment.getStartTime().toString(),
                "endTime", appointment.getEndTime().toString(),
                "appointmentStatus", appointment.getStatus().name()
        ));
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
