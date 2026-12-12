package model;

import exceptions.InvalidEmployeeException;
import exceptions.InvalidSalaryException;

/**
 * Represents a permanent, full-time salaried employee with comprehensive benefits.
 * Demonstrates:
 * - Module 1: Inheritance ('extends' keyword), Method Overriding, Polymorphism
 * - Module 1: 'super' keyword calling parent constructor
 * - Module 2: CSV parsing and String tokenization
 */
public class FullTimeEmployee extends Employee {
    private static final long serialVersionUID = 1L;

    private double annualBonusPercentage; // e.g., 10.0 for 10%

    public FullTimeEmployee(String employeeId, String name, int age, String contactNumber,
                            String email, String department, String designation, String joiningDate,
                            SalaryDetails salaryDetails, SalaryDeduction salaryDeduction,
                            double annualBonusPercentage) {
        super(employeeId, name, age, contactNumber, email, department, designation, joiningDate,
                salaryDetails, salaryDeduction);
        this.annualBonusPercentage = Math.max(0.0, annualBonusPercentage);
    }

    @Override
    public String getEmployeeType() {
        return "Full-Time";
    }

    @Override
    public double calculateGrossSalary() {
        // Full-time employee gross = basic + all configured allowances
        return getSalaryDetails().calculateGrossSalary();
    }

    @Override
    public double calculateNetSalary() {
        double gross = calculateGrossSalary();
        double deductions = getSalaryDeduction().getTotalDeductions();
        return Math.max(0.0, gross - deductions);
    }

    public double getAnnualBonusPercentage() {
        return annualBonusPercentage;
    }

    public void setAnnualBonusPercentage(double annualBonusPercentage) {
        this.annualBonusPercentage = Math.max(0.0, annualBonusPercentage);
    }

    @Override
    public String toCsv() {
        // Format: TYPE,ID,Name,Age,Contact,Email,Department,Designation,JoiningDate,ExtraField,Basic,HRA,DA,TA,Med,Other,PF,PT,IT,OtherDed
        return String.format("FULL_TIME,%s,%s,%d,%s,%s,%s,%s,%s,%.2f,%s,%s",
                getEmployeeId(),
                getName(),
                getAge(),
                getContactNumber(),
                getEmail(),
                getDepartment(),
                getDesignation(),
                getJoiningDate(),
                annualBonusPercentage,
                getSalaryDetails().toCsv(),
                getSalaryDeduction().toCsv()
        );
    }

    public static FullTimeEmployee fromCsvTokens(String[] tokens) throws InvalidEmployeeException, InvalidSalaryException {
        // Expected tokens length >= 20
        if (tokens.length < 20) {
            throw new InvalidEmployeeException("Insufficient tokens for FullTimeEmployee CSV record.");
        }
        String id = tokens[1].trim();
        String name = tokens[2].trim();
        int age = Integer.parseInt(tokens[3].trim());
        String contact = tokens[4].trim();
        String email = tokens[5].trim();
        String dept = tokens[6].trim();
        String desig = tokens[7].trim();
        String joinDate = tokens[8].trim();
        double bonus = Double.parseDouble(tokens[9].trim());

        SalaryDetails salary = SalaryDetails.fromCsvTokens(tokens, 10);
        SalaryDeduction deduction = SalaryDeduction.fromCsvTokens(tokens, 16);

        return new FullTimeEmployee(id, name, age, contact, email, dept, desig, joinDate, salary, deduction, bonus);
    }
}
