package trancetamol.appointment.dto.request;

import java.util.List;

public record DoctorScheduleRequest(
        DoctorSchedulePolicyRequest policy,
        List<WeeklyAvailabilityRequest> weeklyAvailability,
        List<AvailabilityExceptionsRequest> exceptions
) {}
