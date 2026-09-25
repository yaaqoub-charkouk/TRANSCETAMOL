package trancetamol.registration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RegistrationApplication {

	public static void main(String[] args) {
		SpringApplication.run(RegistrationApplication.class, args);
	}

}

// ADTODO: REMOVE TEST TARGET HELP.MD MVNW CMD AMD MVNW

// ADTODO
// Authentication Security
// 3.75 points
// Yes
// No
// Does the user management system provide secure authentication with:

// - Email and password signup/login
// - Properly hashed and salted passwords

// Ask the team to explain their password security implementation.

// Passwords must never be stored in plain text. The team should be able to explain their hashing/salting approach.

// Form Validation
// 3.75 points
// Yes
// No
// Are all forms and user inputs validated in both frontend AND backend?

// Test with invalid inputs (empty fields, wrong formats, SQL injection attempts, XSS attempts, etc.) to verify validation.

// Both client-side and server-side validation must be present.
// Server-side validation is critical for security.

// Secure Connections
// 3.75 points
// Yes
// No
// Is HTTPS used for all backend connections?

// Verify the connection is secure (check browser address bar).

// All communication between frontend and backend must be encrypted using HTTPS.
