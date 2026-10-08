package trancetamol.registration.dto;


import lombok.Builder;

@Builder
public record UpdateInfoDto(    String email,
                                String firstName,
                                String lastName ) {
}
