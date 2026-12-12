package exceptions;

/**
 * Custom checked exception thrown when an employee record contains invalid data
 * (e.g., negative age, blank name, malformed email, or invalid phone number).
 * Demonstrates:
 * - Module 3: Custom Exceptions, Checked Exception hierarchy
 */
public class InvalidEmployeeException extends Exception {
    
    public InvalidEmployeeException(String message) {
        super(message);
    }

    public InvalidEmployeeException(String message, Throwable cause) {
        super(message, cause);
    }
}
