package trancetamol.registration.dto;


// import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import trancetamol.registration.enums.Role;



@Getter
@Builder
public class UserServiceFormDto {
    
    private final String userId;
    // private final String username;
    private final String email;
    private final String firstName;
    private final String lastName;
    // private final String phone;
    private final Role   role;
    // private final boolean termsAccepted;
}
