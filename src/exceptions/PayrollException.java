package exceptions;

/** Base checked exception for payroll processing and validation failures. */
public class PayrollException extends Exception {
    public PayrollException(String message) {
        super(message);
    }

    public PayrollException(String message, Throwable cause) {
        super(message, cause);
    }
}
