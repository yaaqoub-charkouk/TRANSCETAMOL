package trancetamol.registration.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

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
    @Pattern(regexp="^[a-zA-Z_]$", message = "letters, underscores only")
    private String firstName;
    
    @NotBlank
    @Pattern(regexp="^[a-zA-Z_]$", message = "letters, underscores only")
    private String lastName;

    @Pattern(regexp="^[+()0-9.\\s\\-]$", message = "Invalid phone number, (+()0-9.- space) only")
    @NotBlank
    private String phone;

    // validating the role
    @NotBlank
    private String role;
    private boolean termsAccepted = false;

    // --- Getters and Setters ---

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }


    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isTermsAccepted() {
        return termsAccepted;
    }

    public void setTermsAccepted(boolean termsAccepted) {
        this.termsAccepted = termsAccepted;
    }
}