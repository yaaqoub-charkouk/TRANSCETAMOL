package transcetamol.aiservice.dto.external.communication_service;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import transcetamol.aiservice.enums.external.communication_service.ChatSenderType;


public record ChatHistoryMessage(

        @NotNull ChatSenderType senderType,

        @NotBlank
        @Size(max = 10000)
        String content
) {}