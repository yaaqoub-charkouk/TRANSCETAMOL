package transcetamol.medical.exceptions;

public class DiagnosisNotFoundException extends RuntimeException {

    public DiagnosisNotFoundException() {

        super("Diagnosis Not Found !");
    }
}
