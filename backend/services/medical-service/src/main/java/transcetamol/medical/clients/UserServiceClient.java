package transcetamol.medical.clients;


import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import transcetamol.medical.dto.external.user_service.DoctorSummaryBatchRequest;
import transcetamol.medical.dto.external.user_service.DoctorSummaryResponse;

import java.util.List;


@HttpExchange
public interface UserServiceClient {

    @PostExchange("/api/users/internal/doctors/summaries")
    List<DoctorSummaryResponse> getDoctorSummaries(
            @RequestBody DoctorSummaryBatchRequest request
    );


}
