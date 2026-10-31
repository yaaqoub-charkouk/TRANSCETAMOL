package trancetamol.appointment.service;


import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import trancetamol.appointment.dto.request.AvailabilityExceptionsRequest;
import trancetamol.appointment.dto.request.DoctorSchedulePolicyRequest;
import trancetamol.appointment.dto.request.WeeklyAvailabilityRequest;
import trancetamol.appointment.dto.response.AvailabilityExceptionsResponse;
import trancetamol.appointment.dto.response.DoctorSchedulePolicyResponse;
import trancetamol.appointment.dto.response.WeeklyAvailabilityResponse;
import trancetamol.appointment.entity.AvailabilityExceptions;
import trancetamol.appointment.entity.DoctorSchedulePolicy;
import trancetamol.appointment.entity.WeeklyAvailability;
import trancetamol.appointment.mapper.AvailabilityExceptionsMapper;
import trancetamol.appointment.mapper.DoctorSchedulePolicyMapper;
import trancetamol.appointment.mapper.SlotsMapper;
import trancetamol.appointment.mapper.WeeklyAvailabilityMapper;
import trancetamol.appointment.repositories.AvailabilityExceptionsRepository;
import trancetamol.appointment.repositories.DoctorSchedulePolicyRepository;
import trancetamol.appointment.repositories.SlotsRepository;
import trancetamol.appointment.repositories.WeeklyAvailabilityRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AppointmentService {


    private AvailabilityExceptionsRepository availabilityExceptionsRepository;
    private DoctorSchedulePolicyRepository  doctorSchedulePolicyRepository;
    private WeeklyAvailabilityRepository    weeklyAvailabilityRepository;
    private SlotsRepository                 slotsRepository;

    private AvailabilityExceptionsMapper    availabilityExceptionsMapper;
    private WeeklyAvailabilityMapper        weeklyAvailabilityMapper;
    private DoctorSchedulePolicyMapper      doctorSchedulePolicyMapper;
    private SlotsMapper                     slotsMapper;



    public ResponseEntity<Object> fillDoctorSchedulePolicy(UUID doctorId, DoctorSchedulePolicyRequest doctorSchedulePolicyRequest){

        doctorSchedulePolicyRepository.
                save(doctorSchedulePolicyMapper.
                toEntity(doctorId, doctorSchedulePolicyRequest));
//
//        DoctorSchedulePolicy ent = Objects.requireNonNull(doctorSchedulePolicyRepository.findByDoctorId(doctorId).getFirst());
//        System.out.println(ent.getCreatedAt());
//        System.out.println(ent.getBookingHorizonDays());
//        System.out.println(ent.getLateGraceMinutes());
//        System.out.println(ent.getSlotDurationMinutes());

        return ResponseEntity.ok(Map.of(
                "message", "doctor schedule policy has been filled successfully",
                "userId", doctorId,
                "success",true));
    }

    public ResponseEntity<Object> fillWeeklyAvailability(UUID doctorId, WeeklyAvailabilityRequest weeklyAvailabilityRequest){


        weeklyAvailabilityRepository.
                save(weeklyAvailabilityMapper.toEntity(doctorId, weeklyAvailabilityRequest));

//        WeeklyAvailability ent = Objects.requireNonNull(weeklyAvailabilityRepository.findByDoctorId(doctorId).getFirst());
//        System.out.println(ent.getCreatedAt());
//        System.out.println(ent.getDayOfWeek());
//        System.out.println(ent.getStartTime());
//        System.out.println(ent.getEndTime());
        return ResponseEntity.ok(Map.of(
                "message", "doctor weekly availability has been filled successfully",
                "userId", doctorId,
                "success",true));
    }

    public ResponseEntity<Object> fillAvailabilityExceptions(UUID doctorId, AvailabilityExceptionsRequest availabilityExceptionsRequest){


        availabilityExceptionsRepository.
                save(availabilityExceptionsMapper.
                        toEntity(doctorId, availabilityExceptionsRequest));

//        AvailabilityExceptions ent = Objects.requireNonNull(availabilityExceptionsRepository.findByDoctorId(doctorId).getFirst());
//        System.out.println(ent.getCreatedAt());
//        System.out.println(ent.getExceptionDate());
//        System.out.println(ent.getEndTime());
//        System.out.println(ent.getStartTime());


        return ResponseEntity.ok(Map.of(
                "message", "doctor availability exceptions has been filled successfully",
                "userId", doctorId,
                "success",true));
    }

    public ResponseEntity<Object> getDoctorSchedulePolicyAndAvailability(UUID doctorId){


        if (availabilityExceptionsRepository.findByDoctorId(doctorId).isEmpty())
            return  ResponseEntity.notFound().build();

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

    public ResponseEntity<Object> generateSlots(UUID doctorId){

        List<DoctorSchedulePolicy> doctorSchedulePolicy = doctorSchedulePolicyRepository.findByDoctorId(doctorId);
        List<WeeklyAvailability>  weeklyAvailability = weeklyAvailabilityRepository.findByDoctorId(doctorId);
        List<AvailabilityExceptions> availabilityExceptions = availabilityExceptionsRepository.findByDoctorId(doctorId);




        return ResponseEntity.ok("tmp");
    }
}
