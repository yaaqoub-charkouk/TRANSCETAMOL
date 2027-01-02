package trancetamol.registration.dto;

import jakarta.validation.constraints.Email;

public record AdminUpdateUserRequest(
        String firstName,
        String lastName,
        @Email String email
) {}