package transcetamol.medical.dto.internal;

import jakarta.validation.constraints.NotNull;
import transcetamol.medical.enums.external.user_service.UserBloodType;



public record UpdateBloodGroupRequest(
        @NotNull UserBloodType bloodType
) {}