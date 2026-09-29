package transcetamol.medical.exceptions;

public class PrescriptionEmptyException extends RuntimeException {

    public PrescriptionEmptyException() {
        super("A prescription must contain at least one item before finalization");
    }
}