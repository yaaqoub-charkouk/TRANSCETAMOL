package trancetamol.appointment.dto.request;

import jakarta.validation.constraints.NotNull;
import trancetamol.appointment.enums.AttendanceIntent;

public record AttendanceIntentRequest(
        @NotNull AttendanceIntent attendanceIntent
) {}