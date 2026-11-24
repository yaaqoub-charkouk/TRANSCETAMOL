package trancetamol.appointment.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import trancetamol.appointment.dto.request.AppointmentRequest;
import trancetamol.appointment.dto.request.AttendanceIntentRequest;
import trancetamol.appointment.dto.request.DoctorScheduleRequest;
import trancetamol.appointment.dto.request.RescheduleAppointmentRequest;
import trancetamol.appointment.service.AppointmentService;

import java.time.LocalDate;
import java.util.UUID;

@AllArgsConstructor
@RequestMapping("/api/appointment")
@RestController
public class AppointmentController {

    private AppointmentService appointmentService;

    @PreAuthorize(
            "@appointmentSecurity.canManageDoctor(#doctorId, authentication)"
    )
    @PostMapping("/doctors/{doctorId}/schedule")
    public ResponseEntity<Object> fillDoctorSchedulePolicy(@RequestBody DoctorScheduleRequest doctorScheduleRequest,
                                                           @PathVariable UUID doctorId){
        return appointmentService.configureSchedule(doctorId, doctorScheduleRequest);
    }

 
    @GetMapping("/doctors/{doctorId}/doctor-schedulePolicy-and-availability")
    public ResponseEntity<Object> getDoctorSchedulePolicyAndAvailability(@PathVariable UUID doctorId){

        return appointmentService.getConfiguredSchedule(doctorId);
    }

    @GetMapping("/slots/{doctorId}")
    public ResponseEntity<Object> getDoctorSlots(
            @PathVariable UUID doctorId) {

        return ResponseEntity.ok(
                appointmentService.getDoctorSlots(doctorId)
        );
    }

    @PreAuthorize("hasRole('PATIENT')")
    @PostMapping("/appointments")
    public ResponseEntity<Object> bookAppointment(
            @RequestBody AppointmentRequest request
    ) {
        return appointmentService.bookAppointment(request);
    }

    @PreAuthorize(
            "@appointmentSecurity.canManageDoctor(#doctorId, authentication)"
    )
    @GetMapping("/appointments/pending")
    public ResponseEntity<Object> getPendingAppointments(
            @RequestParam UUID doctorId
    ) {
        return appointmentService.getPendingAppointments(doctorId);
    }

    @PostMapping("/appointments/{appointmentId}/confirm")
    public ResponseEntity<Object> confirmAppointment(
            @PathVariable UUID appointmentId
    ) {
        return appointmentService.confirmAppointment(appointmentId);
    }

    @PostMapping("/appointments/{appointmentId}/reject")
    public ResponseEntity<Object> rejectAppointment(
            @PathVariable UUID appointmentId
    ) {
        return appointmentService.rejectAppointment(appointmentId);
    }

    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/appointments/me")
    public ResponseEntity<Object> getMyAppointments() {
        return appointmentService.getMyAppointments();
    }

    @PreAuthorize(
            "@appointmentSecurity.canManageDoctor(#doctorId, authentication)"
    )
    @GetMapping("/doctors/{doctorId}/appointments")
    public ResponseEntity<Object> getDoctorAppointments(
            @PathVariable UUID doctorId
    ) {
        return appointmentService.getDoctorAppointments(doctorId);
    }

    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'SECRETARY', 'ADMIN')")
    @PostMapping("/appointments/{appointmentId}/cancel")
    public ResponseEntity<Object> cancelAppointment(
            @PathVariable UUID appointmentId
    ) {
        return appointmentService.cancelAppointment(appointmentId);
    }

    @PreAuthorize(
            "hasAnyRole('PATIENT', 'DOCTOR', 'SECRETARY', 'ADMIN')"
    )
    @PostMapping("/appointments/{appointmentId}/reschedule")
    public ResponseEntity<Object> rescheduleAppointment(
            @PathVariable UUID appointmentId,
            @Valid @RequestBody RescheduleAppointmentRequest request
    ) {
        return appointmentService.rescheduleAppointment(
                appointmentId,
                request
        );
    }

//ADTODO:  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @GetMapping("/doctors/{doctorId}/slots")
    public ResponseEntity<Object> getAvailableDoctorSlots(
            @PathVariable UUID doctorId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        return appointmentService.getAvailableDoctorSlots(doctorId,
                from,
                to
        );
    }


    @PreAuthorize("hasRole('PATIENT')")
    @PutMapping("/appointments/{appointmentId}/attendance-intent")
    public ResponseEntity<Object> updateAttendanceIntent(
            @PathVariable UUID appointmentId,
            @Valid @RequestBody AttendanceIntentRequest request
    ) {
        return appointmentService.updateAttendanceIntent(
                appointmentId,
                request
        );
    }


    
}
