package trancetamol.registration.dto;

public record PasswordRecord(

        String type,
        String value,
        boolean temporary

) {}