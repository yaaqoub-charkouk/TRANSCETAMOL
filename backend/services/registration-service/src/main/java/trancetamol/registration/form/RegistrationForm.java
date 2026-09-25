package trancetamol.registration.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import trancetamol.registration.enums.Role;





@Getter
@Setter
public class RegistrationForm {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max=30, message = "Number of characters must be 3-30 characters")
    @Pattern(regexp="^[A-Za-z0-9_]+$", message = "Letters, digits, underscores only")
    private String username;

    @Email(message = "Must be a valid email")
    @NotBlank(message = "Email is required")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Size(min=8, max=64, message = "Password must be 8-64 chars")
    @NotBlank
    private String password;

    @NotBlank
    @Pattern(regexp="^[a-zA-Z_]+$", message = "letters, underscores only")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;
    
    @NotBlank
    @Pattern(regexp="^[a-zA-Z_]+$", message = "letters, underscores only")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;

//    @Pattern(regexp="^[+()0-9.\\s\\-]+$", message = "Invalid phone number, (+()0-9.- space) only")
//    @NotBlank
//    private String phone;

    @NotNull(message="role is required")
    private Role role;

    @AssertTrue(message="you must accept the terms")
    private boolean termsAccepted;

 
}