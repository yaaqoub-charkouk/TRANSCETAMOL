package trancetamol.registration.dto;


import lombok.Builder;

@Builder
public record UpdatePasswordDto(

        String currentPassword,
        String newPassword,
        String confirmation
) {
}
