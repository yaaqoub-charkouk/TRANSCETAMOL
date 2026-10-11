package trancetamol.registration.dto;


import lombok.Builder;

@Builder
public record UpdatePasswordDto(

        String userName,
        String currentPassword,
        String newPassword,
        String confirmation
) {
}
