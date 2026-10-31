package trancetamol.appointment.mapper;

import org.springframework.stereotype.Component;
import trancetamol.appointment.dto.request.DoctorSchedulePolicyRequest;
import trancetamol.appointment.dto.response.DoctorSchedulePolicyResponse;
import trancetamol.appointment.entity.DoctorSchedulePolicy;

import java.util.UUID;

@Component
public class DoctorSchedulePolicyMapper {

    public DoctorSchedulePolicy toEntity(UUID doctorId, DoctorSchedulePolicyRequest doctorSchedulePolicyRequest){
        return new DoctorSchedulePolicy(
                doctorId,
                doctorSchedulePolicyRequest.timeZone(),
                doctorSchedulePolicyRequest.slotDurationMinutes(),
                doctorSchedulePolicyRequest.lateGraceMinutes(),
                doctorSchedulePolicyRequest.bookingHorizonDays());
    }

    public DoctorSchedulePolicyResponse toResponse(DoctorSchedulePolicy doctorSchedulePolicy){
        return new DoctorSchedulePolicyResponse(
                doctorSchedulePolicy.getTimeZone(),
                doctorSchedulePolicy.getSlotDurationMinutes(),
                doctorSchedulePolicy.getLateGraceMinutes(),
                doctorSchedulePolicy.getBookingHorizonDays());
    }
}
