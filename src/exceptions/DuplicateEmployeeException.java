package exceptions;

/**
 * Custom checked exception thrown when attempting to add an employee with an ID
 * that is already registered in the system.
 * Demonstrates:
 * - Module 3: Custom Exceptions, Checked Exception hierarchy
 */
public class DuplicateEmployeeException extends Exception {

    public DuplicateEmployeeException(String message) {
        super(message);
    }

    public DuplicateEmployeeException(String message, Throwable cause) {
        super(message, cause);
    }
}
