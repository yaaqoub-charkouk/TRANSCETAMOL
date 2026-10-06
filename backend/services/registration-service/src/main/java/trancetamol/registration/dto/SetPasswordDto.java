package trancetamol.registration.dto;

public record SetPasswordDto(

        String type,
        String value,
        boolean temporary

) {}