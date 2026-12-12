package exceptions;

/**
 * Custom checked exception thrown when attempting to generate a payroll record
 * for an employee for a month and year that has already been processed.
 * Demonstrates:
 * - Module 3: Custom Exceptions, Checked Exception hierarchy
 */
public class PayrollAlreadyProcessedException extends PayrollException {

    public PayrollAlreadyProcessedException(String message) {
        super(message);
    }

    public PayrollAlreadyProcessedException(String message, Throwable cause) {
        super(message, cause);
    }
}
