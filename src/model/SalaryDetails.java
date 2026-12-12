package model;

import exceptions.InvalidSalaryException;
import java.io.Serializable;

/**
 * Encapsulates all salary allowances and earnings for an employee.
 * Demonstrates:
 * - Module 1: Encapsulation (private fields, getters/setters)
 * - Module 1: Constructors, 'this' keyword
 * - Module 2: String formatting and parsing
 * - Module 3: Validation and throwing Custom Checked Exceptions
 */
public class SalaryDetails implements Serializable {
    private static final long serialVersionUID = 1L;

    private double basicSalary;
    private double hra;               // House Rent Allowance
    private double da;                // Dearness Allowance
    private double ta;                // Travel Allowance
    private double medicalAllowance;
    private double otherAllowances;

    // Default constructor
    public SalaryDetails() {
        this(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    }

    // Parameterized constructor
    public SalaryDetails(double basicSalary, double hra, double da, double ta,
                         double medicalAllowance, double otherAllowances) {
        this.basicSalary = Math.max(0.0, basicSalary);
        this.hra = Math.max(0.0, hra);
        this.da = Math.max(0.0, da);
        this.ta = Math.max(0.0, ta);
        this.medicalAllowance = Math.max(0.0, medicalAllowance);
        this.otherAllowances = Math.max(0.0, otherAllowances);
    }

    /**
     * Factory method with comprehensive validation.
     */
    public static SalaryDetails createValidated(double basic, double hra, double da, double ta,
                                                double medical, double other) throws InvalidSalaryException {
        if (basic < 0 || hra < 0 || da < 0 || ta < 0 || medical < 0 || other < 0) {
            throw new InvalidSalaryException("Salary components and allowances cannot be negative.");
        }
        return new SalaryDetails(basic, hra, da, ta, medical, other);
    }

    /**
     * Standard percentage-based allowance generator (common in Indian enterprise payroll).
     * HRA = 40% of Basic, DA = 20% of Basic, TA = 5% of Basic, Medical = flat 1500, Other = 1000
     */
    public static SalaryDetails createStandardAllowances(double basicSalary) throws InvalidSalaryException {
        if (basicSalary <= 0) {
            throw new InvalidSalaryException("Basic salary must be greater than zero to compute allowances.");
        }
        double hra = Math.round(basicSalary * 0.40 * 100.0) / 100.0;
        double da = Math.round(basicSalary * 0.20 * 100.0) / 100.0;
        double ta = Math.round(basicSalary * 0.05 * 100.0) / 100.0;
        double medical = 1500.0;
        double other = 1000.0;
        return new SalaryDetails(basicSalary, hra, da, ta, medical, other);
    }

    // Calculation methods
    public double getTotalAllowances() {
        return hra + da + ta + medicalAllowance + otherAllowances;
    }

    public double calculateGrossSalary() {
        return basicSalary + getTotalAllowances();
    }

    // Getters and Setters with validation
    public double getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(double basicSalary) throws InvalidSalaryException {
        if (basicSalary < 0) throw new InvalidSalaryException("Basic salary cannot be negative.");
        this.basicSalary = basicSalary;
    }

    public double getHra() {
        return hra;
    }

    public void setHra(double hra) throws InvalidSalaryException {
        if (hra < 0) throw new InvalidSalaryException("HRA cannot be negative.");
        this.hra = hra;
    }

    public double getDa() {
        return da;
    }

    public void setDa(double da) throws InvalidSalaryException {
        if (da < 0) throw new InvalidSalaryException("DA cannot be negative.");
        this.da = da;
    }

    public double getTa() {
        return ta;
    }

    public void setTa(double ta) throws InvalidSalaryException {
        if (ta < 0) throw new InvalidSalaryException("TA cannot be negative.");
        this.ta = ta;
    }

    public double getMedicalAllowance() {
        return medicalAllowance;
    }

    public void setMedicalAllowance(double medicalAllowance) throws InvalidSalaryException {
        if (medicalAllowance < 0) throw new InvalidSalaryException("Medical allowance cannot be negative.");
        this.medicalAllowance = medicalAllowance;
    }

    public double getOtherAllowances() {
        return otherAllowances;
    }

    public void setOtherAllowances(double otherAllowances) throws InvalidSalaryException {
        if (otherAllowances < 0) throw new InvalidSalaryException("Other allowances cannot be negative.");
        this.otherAllowances = otherAllowances;
    }

    /**
     * Converts to CSV representation for file persistence.
     */
    public String toCsv() {
        return String.format("%.2f,%.2f,%.2f,%.2f,%.2f,%.2f",
                basicSalary, hra, da, ta, medicalAllowance, otherAllowances);
    }

    /**
     * Parses from CSV tokens.
     */
    public static SalaryDetails fromCsvTokens(String[] tokens, int startIndex) throws InvalidSalaryException {
        try {
            double basic = Double.parseDouble(tokens[startIndex].trim());
            double hra = Double.parseDouble(tokens[startIndex + 1].trim());
            double da = Double.parseDouble(tokens[startIndex + 2].trim());
            double ta = Double.parseDouble(tokens[startIndex + 3].trim());
            double medical = Double.parseDouble(tokens[startIndex + 4].trim());
            double other = Double.parseDouble(tokens[startIndex + 5].trim());
            return createValidated(basic, hra, da, ta, medical, other);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            throw new InvalidSalaryException("Error parsing salary details from record: " + e.getMessage());
        }
    }

    @Override
    public String toString() {
        return String.format("Basic: %.2f | HRA: %.2f | DA: %.2f | TA: %.2f | Medical: %.2f | Other: %.2f | Total Allowances: %.2f",
                basicSalary, hra, da, ta, medicalAllowance, otherAllowances, getTotalAllowances());
    }
}
