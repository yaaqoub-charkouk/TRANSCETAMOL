package trancetamol.appointment.mapper;

import org.springframework.stereotype.Component;
import trancetamol.appointment.dto.response.AppointmentsResponse;
import trancetamol.appointment.entity.Appointments;

@Component
public record AppointmentMapper() {

    public AppointmentsResponse toAppointmentResponse(
            Appointments appointment
    ) {
        return new AppointmentsResponse(
                appointment.getId(),
                appointment.getDoctorId(),
                appointment.getPatientId(),
                appointment.getSlotId(),
                appointment.getStartTime(),
                appointment.getEndTime(),
                appointment.getStatus()
        );
    }

}
