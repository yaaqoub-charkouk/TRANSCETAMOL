package transcetamol.aiservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import transcetamol.aiservice.dto.external.communication_service.ChatHistoryMessage;

import java.util.List;
import java.util.UUID;


public record ChatRequest(
        @NotBlank(message = "Message must not be blank")
        String message,

        UUID patientId,

        @NotNull
        @Size(max = 20)
        List<@NotNull @Valid ChatHistoryMessage> history
) {}
