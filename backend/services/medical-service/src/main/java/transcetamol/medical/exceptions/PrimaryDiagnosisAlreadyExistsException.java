package transcetamol.medical.exceptions;

public class PrimaryDiagnosisAlreadyExistsException extends RuntimeException {
    public PrimaryDiagnosisAlreadyExistsException() {
        super("This consultation already has a primary diagnosis");
    }
}
