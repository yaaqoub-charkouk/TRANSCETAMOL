package transcetamol.medical.clients;


import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import transcetamol.medical.dto.external.user_service.DoctorPublicResponse;
import transcetamol.medical.dto.external.user_service.DoctorSummaryBatchRequest;
import transcetamol.medical.dto.external.user_service.DoctorSummaryResponse;

import java.util.List;
import java.util.UUID;


@HttpExchange
public interface UserServiceClient {

    @PostExchange("/api/users/internal/doctors/summaries")
    List<DoctorSummaryResponse> getDoctorSummaries(
            @RequestBody DoctorSummaryBatchRequest request
    );

    @GetExchange("/api/users/doctors/{userId}")
    DoctorPublicResponse getDoctorPublic(
            @PathVariable UUID userId
    );

    // for consultation authorization
    @GetExchange("/internal/doctors/{doctorId}/patients/{patientId}/active")
    boolean hasActiveDoctorPatientRelationship(
            @PathVariable UUID doctorId,
            @PathVariable UUID patientId
    );


    // create a doctor-patient relationship
    @PostExchange("/doctors/{doctorId}/patients/{patientId}")
    void assignPatientToDoctor(
            @PathVariable UUID doctorId,
            @PathVariable UUID patientId
    );

}
