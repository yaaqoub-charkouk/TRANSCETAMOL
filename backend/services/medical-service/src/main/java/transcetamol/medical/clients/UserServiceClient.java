package transcetamol.medical.clients;


import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import transcetamol.medical.dto.external.user_service.DoctorPublicResponse;
import transcetamol.medical.dto.external.user_service.DoctorSummaryBatchRequest;
import transcetamol.medical.dto.external.user_service.DoctorSummaryResponse;
import transcetamol.medical.dto.external.user_service.UserSummaryResponse;

import java.util.List;
import java.util.UUID;


@HttpExchange
public interface UserServiceClient {

    @PostExchange("/internal/doctors/summaries") // todo: problem , check what is the correct endpoint implemented by tahalla 
    List<DoctorSummaryResponse> getDoctorSummaries( // todo: check if tahalla has implemented it or not .
            @RequestBody DoctorSummaryBatchRequest request
    );

    @GetExchange("/api/user/doctors/{id}/public")
    DoctorPublicResponse getDoctorPublic(
            @PathVariable("id") UUID userId
    );

    // for consultation authorization
    @GetExchange("/internal/doctors/{doctorId}/patients/{patientId}/active")
    boolean hasActiveDoctorPatientRelationship(
            @PathVariable UUID doctorId,
            @PathVariable UUID patientId
    );


    // create a doctor-patient relationship
    @PostExchange("/api/user/doctors/{doctorId}/patients/{patientId}")
    void assignPatientToDoctor(
            @PathVariable UUID doctorId,
            @PathVariable UUID patientId
    );


    @GetExchange("/internal/users/{id}/summary") // just added
    UserSummaryResponse getUserSummary(
            @PathVariable("id") UUID userId
    );

}
