package trancetamol.appointment.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record DoctorScheduleRequest(

        @NotNull(message = "Doctor schedule policy is required")
        @Valid
        DoctorSchedulePolicyRequest policy,

        @NotEmpty(message = "At least one weekly availability is required")
        List<@NotNull @Valid WeeklyAvailabilityRequest> weeklyAvailability,

        @NotEmpty(message = "At least one availability exception is required")
        List<@NotNull @Valid AvailabilityExceptionsRequest> availabilityExceptions

) {}