package transcetamol.medical.clients;


import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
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

    @PostExchange("/internal/doctors/summaries")
    List<DoctorSummaryResponse> getDoctorSummaries(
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

    @GetExchange("/internal/family/parents/{parentId}/children/{childId}/approved")
    Boolean isApprovedParent(
            @PathVariable("parentId") UUID parentId,
            @PathVariable("childId") UUID childId
    );


    // create a doctor-patient relationship
    @PostExchange("/api/user/doctors/me/patients/{patientId}")
    void assignPatientToDoctor(
            @RequestHeader("Authorization") String authorization,
            @PathVariable UUID patientId
    );


    @GetExchange("/internal/users/batch")
    List<UserSummaryResponse> getUsersBatch(@RequestParam("ids") List<UUID> ids);

    @GetExchange("/internal/users/{id}/summary") // just added
    UserSummaryResponse getUserSummary(
            @PathVariable("id") UUID userId
    );

}
