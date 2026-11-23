package trancetamol.appointment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "appointment")
public record AppointmentProperties(
        int bookingHorizonDays
) {}
