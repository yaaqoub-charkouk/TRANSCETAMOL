package trancetamol.registration.dto;


import lombok.Builder;

@Builder
public record UpdateInfoDto(
        String userName,
        String email,
                                String password,
                                String firstName,
                                String lastName ) {
}
