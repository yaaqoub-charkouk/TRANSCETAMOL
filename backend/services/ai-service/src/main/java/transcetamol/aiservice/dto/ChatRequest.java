package transcetamol.aiservice.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;


public record ChatRequest(
        @NotBlank(message = "Message must not be blank")
        String message,

        UUID patientId
) {
}