package trancetamol.appointment.dto.response;


public record DoctorSchedulePolicyResponse(
        String  timeZone,
        int     slotDurationMinutes,
        int     lateGraceMinutes,
        int     bookingHorizonDays) {
}
