package transcetamol.medical.dto.external.user_service;


import lombok.Getter;

import java.util.UUID;



@Getter
public class UserSummaryResponse {

    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private UUID profilePictureId;
}