package transcetamol.medical.dto.external.user_service;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Set;
import java.util.UUID;



@Getter
@AllArgsConstructor
public class DoctorSummaryBatchRequest {

    private Set<UUID> doctorIds;
}