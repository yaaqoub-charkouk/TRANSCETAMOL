package trancetamol.appointment.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trancetamol.appointment.dto.request.AvailabilityExceptionsRequest;
import trancetamol.appointment.dto.request.DoctorSchedulePolicyRequest;
import trancetamol.appointment.dto.request.WeeklyAvailabilityRequest;
import trancetamol.appointment.service.AppointmentService;

import java.util.UUID;

@AllArgsConstructor
@RequestMapping("/api/appointment")
@RestController
public class AppointmentController {

    private AppointmentService appointmentService;

    @GetMapping("/retriev/doctor-schedulePolicy-and-availability/{doctorId}")
    public ResponseEntity<Object> getDoctorSchedulePolicyAndAvailability(@PathVariable UUID doctorId){

        return appointmentService.getDoctorSchedulePolicyAndAvailability(doctorId);
    }
    
    @PostMapping("/fill/doctor-schedule-policy/{doctorId}")
    public ResponseEntity<Object> fillDoctorSchedulePolicy(@RequestBody DoctorSchedulePolicyRequest doctorSchedulePolicyRequest, @PathVariable UUID doctorId){
        return appointmentService.fillDoctorSchedulePolicy(doctorId, doctorSchedulePolicyRequest);
    }

    @PostMapping("/fill/weekly-availability/{doctorId}")
    public ResponseEntity<Object> fillWeeklyAvailability(@RequestBody WeeklyAvailabilityRequest weeklyAvailabilityRequest, @PathVariable UUID doctorId){
        return appointmentService.fillWeeklyAvailability(doctorId, weeklyAvailabilityRequest);
    }

    @PostMapping("/fill/availability-exceptions/{doctorId}")
    public ResponseEntity<Object> fillAvailabilityExceptions(@RequestBody AvailabilityExceptionsRequest availabilityExceptionsRequest, @PathVariable UUID doctorId){
        return appointmentService.fillAvailabilityExceptions(doctorId, availabilityExceptionsRequest);
    }

    
}
