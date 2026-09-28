package transcetamol.bffservice.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class DashboardDoctorResponse {

    private String firstName;

    private String lastName;

    // Nullable.
    private String specialtyName;

    // Nullable: frontend displays a default avatar.
    private UUID profilePictureId;
}