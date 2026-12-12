package model;

import exceptions.InvalidSalaryException;
import interfaces.PayrollCalculator;
import java.io.Serializable;

/**
 * Encapsulates statutory and voluntary deductions for an employee.
 * Demonstrates:
 * - Module 1: Encapsulation (private fields, getters/setters)
 * - Module 1: Constructors, 'this' keyword
 * - Module 2: Numeric calculations, String formatting
 * - Module 3: Custom exception handling
 */
public class SalaryDeduction implements Serializable {
    private static final long serialVersionUID = 1L;

    private double providentFund;    // PF (typically 12% of Basic)
    private double professionalTax;   // PT (typically flat INR 200)
    private double incomeTax;         // TDS (Tax Deducted at Source)
    private double otherDeductions;   // e.g., insurance, loan EMI, welfare

    public SalaryDeduction() {
        this(0.0, 0.0, 0.0, 0.0);
    }

    public SalaryDeduction(double providentFund, double professionalTax, double incomeTax, double otherDeductions) {
        this.providentFund = Math.max(0.0, providentFund);
        this.professionalTax = Math.max(0.0, professionalTax);
        this.incomeTax = Math.max(0.0, incomeTax);
        this.otherDeductions = Math.max(0.0, otherDeductions);
    }

    /**
     * Factory method validating deductions against negative numbers.
     */
    public static SalaryDeduction createValidated(double pf, double pt, double it, double other)
            throws InvalidSalaryException {
        if (pf < 0 || pt < 0 || it < 0 || other < 0) {
            throw new InvalidSalaryException("Deductions cannot be negative values.");
        }
        return new SalaryDeduction(pf, pt, it, other);
    }

    /**
     * Calculates standard project statutory deductions:
     * - PF = 12% of Basic Salary
     * - Professional Tax = INR 200 (if Gross > 15000), else 0
     * - Income Tax = calculated via statutory annual slab estimation
     * - Other Deductions = flat 500 (welfare/insurance)
     */
    public static SalaryDeduction createStandardDeductions(double basicSalary, double grossSalary)
            throws InvalidSalaryException {
        if (basicSalary < 0 || grossSalary < 0) {
            throw new InvalidSalaryException("Salary cannot be negative when computing deductions.");
        }
        double pf = Math.round(basicSalary * PayrollCalculator.STANDARD_PF_RATE * 100.0) / 100.0;
        double pt = (grossSalary > PayrollCalculator.STANDARD_PROF_TAX_SLAB_LIMIT)
                ? PayrollCalculator.STANDARD_PROF_TAX : 0.0;
        double annualGross = grossSalary * 12.0;
        double it = PayrollCalculator.estimateMonthlyIncomeTax(annualGross);
        double other = 500.0; // standard employee benefit / insurance contribution
        return new SalaryDeduction(pf, pt, it, other);
    }

    public double getTotalDeductions() {
        return providentFund + professionalTax + incomeTax + otherDeductions;
    }

    // Getters and Setters with validation
    public double getProvidentFund() {
        return providentFund;
    }

    public void setProvidentFund(double providentFund) throws InvalidSalaryException {
        if (providentFund < 0) throw new InvalidSalaryException("Provident Fund cannot be negative.");
        this.providentFund = providentFund;
    }

    public double getProfessionalTax() {
        return professionalTax;
    }

    public void setProfessionalTax(double professionalTax) throws InvalidSalaryException {
        if (professionalTax < 0) throw new InvalidSalaryException("Professional Tax cannot be negative.");
        this.professionalTax = professionalTax;
    }

    public double getIncomeTax() {
        return incomeTax;
    }

    public void setIncomeTax(double incomeTax) throws InvalidSalaryException {
        if (incomeTax < 0) throw new InvalidSalaryException("Income Tax cannot be negative.");
        this.incomeTax = incomeTax;
    }

    public double getOtherDeductions() {
        return otherDeductions;
    }

    public void setOtherDeductions(double otherDeductions) throws InvalidSalaryException {
        if (otherDeductions < 0) throw new InvalidSalaryException("Other Deductions cannot be negative.");
        this.otherDeductions = otherDeductions;
    }

    /**
     * Converts to CSV representation for file persistence.
     */
    public String toCsv() {
        return String.format("%.2f,%.2f,%.2f,%.2f",
                providentFund, professionalTax, incomeTax, otherDeductions);
    }

    /**
     * Parses from CSV tokens.
     */
    public static SalaryDeduction fromCsvTokens(String[] tokens, int startIndex) throws InvalidSalaryException {
        try {
            double pf = Double.parseDouble(tokens[startIndex].trim());
            double pt = Double.parseDouble(tokens[startIndex + 1].trim());
            double it = Double.parseDouble(tokens[startIndex + 2].trim());
            double other = Double.parseDouble(tokens[startIndex + 3].trim());
            return createValidated(pf, pt, it, other);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            throw new InvalidSalaryException("Error parsing deductions from record: " + e.getMessage());
        }
    }

    @Override
    public String toString() {
        return String.format("PF: %.2f | Prof Tax: %.2f | IT: %.2f | Other Ded: %.2f | Total Deductions: %.2f",
                providentFund, professionalTax, incomeTax, otherDeductions, getTotalDeductions());
    }
}
