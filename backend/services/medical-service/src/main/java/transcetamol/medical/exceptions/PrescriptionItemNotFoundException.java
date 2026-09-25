package transcetamol.medical.exceptions;

public class PrescriptionItemNotFoundException extends RuntimeException {

    public PrescriptionItemNotFoundException() {
        super("Prescription item not found");
    }
}
