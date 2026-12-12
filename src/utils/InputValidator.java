package utils;

import exceptions.InvalidEmployeeException;
import exceptions.InvalidSalaryException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Robust utility class for validating user and record inputs.
 * Demonstrates:
 * - Module 2: String validation, Regular Expressions, Wrapper classes
 * - Module 3: Custom exception throwing
 */
public final class InputValidator {

    // Regex patterns
    private static final Pattern ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{3,15}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z ]{2,50}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Private constructor to prevent instantiation (Utility pattern)
    private InputValidator() {}

    /**
     * Validates employee ID format.
     */
    public static String validateEmployeeId(String id) throws InvalidEmployeeException {
        if (id == null || !ID_PATTERN.matcher(id.trim()).matches()) {
            throw new InvalidEmployeeException("Invalid Employee ID. Must be 3-15 alphanumeric characters (e.g., EMP101).");
        }
        return id.trim().toUpperCase();
    }

    /**
     * Validates employee name.
     */
    public static String validateName(String name) throws InvalidEmployeeException {
        if (name == null || !NAME_PATTERN.matcher(name.trim()).matches()) {
            throw new InvalidEmployeeException("Invalid Name. Must contain only letters and spaces (2-50 characters).");
        }
        return name.trim();
    }

    /**
     * Validates age between 18 and 70.
     */
    public static int validateAge(int age) throws InvalidEmployeeException {
        if (age < 18 || age > 70) {
            throw new InvalidEmployeeException("Invalid Age: " + age + ". Employee age must be between 18 and 70.");
        }
        return age;
    }

    /**
     * Validates 10-digit phone number.
     */
    public static String validatePhone(String phone) throws InvalidEmployeeException {
        if (phone == null || !PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new InvalidEmployeeException("Invalid Phone Number. Must be exactly 10 numeric digits.");
        }
        return phone.trim();
    }

    /**
     * Validates email address format.
     */
    public static String validateEmail(String email) throws InvalidEmployeeException {
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new InvalidEmployeeException("Invalid Email format (e.g., user@company.com).");
        }
        return email.trim().toLowerCase();
    }

    /**
     * Validates date format YYYY-MM-DD.
     */
    public static String validateDate(String dateStr) throws InvalidEmployeeException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return LocalDate.now().format(DATE_FORMATTER);
        }
        try {
            LocalDate parsed = LocalDate.parse(dateStr.trim(), DATE_FORMATTER);
            return parsed.format(DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new InvalidEmployeeException("Invalid Date format. Expected YYYY-MM-DD (e.g., 2026-05-15).");
        }
    }

    /**
     * Validates non-negative salary amount.
     */
    public static double validateNonNegativeSalary(double amount, String fieldName) throws InvalidSalaryException {
        if (!Double.isFinite(amount) || amount < 0) {
            throw new InvalidSalaryException(fieldName + " must be a finite, non-negative amount.");
        }
        return Math.round(amount * 100.0) / 100.0;
    }

    /** Validates a strictly positive basic salary. */
    public static double validatePositiveSalary(double amount, String fieldName) throws InvalidSalaryException {
        validateNonNegativeSalary(amount, fieldName);
        if (amount <= 0) {
            throw new InvalidSalaryException(fieldName + " must be greater than zero.");
        }
        return Math.round(amount * 100.0) / 100.0;
    }

    /**
     * Validates payroll month (1-12).
     */
    public static int validateMonth(int month) throws InvalidEmployeeException {
        if (month < 1 || month > 12) {
            throw new InvalidEmployeeException("Invalid Month: " + month + ". Must be between 1 and 12.");
        }
        return month;
    }

    /**
     * Validates payroll year (2000-2100).
     */
    public static int validateYear(int year) throws InvalidEmployeeException {
        if (year < 2000 || year > 2100) {
            throw new InvalidEmployeeException("Invalid Year: " + year + ". Must be between 2000 and 2100.");
        }
        return year;
    }
}
