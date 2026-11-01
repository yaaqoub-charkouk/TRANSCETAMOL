package trancetamol.appointment.dto.request;


public record DoctorSchedulePolicyRequest(
        String  timeZone,
        int     slotDurationMinutes,
        int     lateGraceMinutes,
        int     bookingHorizonDays) {
}
