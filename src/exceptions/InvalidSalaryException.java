package exceptions;

/**
 * Custom checked exception thrown when salary components (basic, allowances, deductions)
 * are negative, illogical, or out of acceptable bounds.
 * Demonstrates:
 * - Module 3: Custom Exceptions, Checked Exception hierarchy
 */
public class InvalidSalaryException extends Exception {

    public InvalidSalaryException(String message) {
        super(message);
    }

    public InvalidSalaryException(String message, Throwable cause) {
        super(message, cause);
    }
}
