package trancetamol.registration.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


enum Role{
    DOCTOR,PATIENT,RESPONSIBLE,SECRETARY,ADMIN
}

@Getter
@Setter
public class RegistrationForm {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max=30, message = "Number of characters must be 3-30 characters")
    @Pattern(regexp="^[A-Za-z0-9_]+$", message = "Letters, digits, underscores only")
    private String username;

    @Email(message = "Must be a valid email")
    @NotBlank(message = "Email is required")
    private String email;

    @Size(min=8, max=64, message = "Password must be 8-64 chars")
    @NotBlank
    private String password;

    @NotBlank
    @Pattern(regexp="^[a-zA-Z_]+$", message = "letters, underscores only")
    private String firstName;
    
    @NotBlank
    @Pattern(regexp="^[a-zA-Z_]+$", message = "letters, underscores only")
    private String lastName;

    @Pattern(regexp="^[+()0-9.\\s\\-]+$", message = "Invalid phone number, (+()0-9.- space) only")
    @NotBlank
    private String phone;

    // validating the role
    @NotNull(message="role is required")
    private Role role;

    @AssertTrue(message="you must accept the terms")
    private boolean termsAccepted;

 
}