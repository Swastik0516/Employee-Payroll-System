package model;

import exceptions.InvalidEmployeeException;
import exceptions.InvalidSalaryException;

/**
 * Represents an hourly or contracted part-time employee.
 * Demonstrates:
 * - Module 1: Inheritance, Method Overriding, Dynamic Method Dispatch (Polymorphism)
 * - Module 1: 'super' keyword
 * - Module 2: Numeric conversions and Wrapper classes
 */
public class PartTimeEmployee extends Employee {
    private static final long serialVersionUID = 1L;

    private double hourlyRate;
    private int hoursWorked;

    public PartTimeEmployee(String employeeId, String name, int age, String contactNumber,
                            String email, String department, String designation, String joiningDate,
                            SalaryDetails salaryDetails, SalaryDeduction salaryDeduction,
                            double hourlyRate, int hoursWorked) {
        super(employeeId, name, age, contactNumber, email, department, designation, joiningDate,
                salaryDetails, salaryDeduction);
        this.hourlyRate = Math.max(0.0, hourlyRate);
        this.hoursWorked = Math.max(0, hoursWorked);
    }

    @Override
    public String getEmployeeType() {
        return "Part-Time";
    }

    /**
     * Polymorphic calculation for part-time employee:
     * Basic is computed from (hourlyRate * hoursWorked).
     * Gross includes calculated basic plus any stipends/allowances.
     */
    @Override
    public double calculateGrossSalary() {
        double computedBasic = hourlyRate * hoursWorked;
        // If salaryDetails basic wasn't explicitly set, use hourly computed basic
        double allowances = getSalaryDetails().getTotalAllowances();
        return computedBasic + allowances;
    }

    @Override
    public double calculateNetSalary() {
        double gross = calculateGrossSalary();
        double deductions = getSalaryDeduction().getTotalDeductions();
        return Math.max(0.0, gross - deductions);
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = Math.max(0.0, hourlyRate);
    }

    public int getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(int hoursWorked) {
        this.hoursWorked = Math.max(0, hoursWorked);
    }

    @Override
    public String toCsv() {
        // Format: TYPE,ID,Name,Age,Contact,Email,Department,Designation,JoiningDate,ExtraField,Basic,HRA,DA,TA,Med,Other,PF,PT,IT,OtherDed
        // ExtraField stores hourlyRate:hoursWorked
        String extraField = String.format("%.2f:%d", hourlyRate, hoursWorked);
        return String.format("PART_TIME,%s,%s,%d,%s,%s,%s,%s,%s,%s,%s,%s",
                getEmployeeId(),
                getName(),
                getAge(),
                getContactNumber(),
                getEmail(),
                getDepartment(),
                getDesignation(),
                getJoiningDate(),
                extraField,
                getSalaryDetails().toCsv(),
                getSalaryDeduction().toCsv()
        );
    }

    public static PartTimeEmployee fromCsvTokens(String[] tokens) throws InvalidEmployeeException, InvalidSalaryException {
        if (tokens.length < 20) {
            throw new InvalidEmployeeException("Insufficient tokens for PartTimeEmployee CSV record.");
        }
        String id = tokens[1].trim();
        String name = tokens[2].trim();
        int age = Integer.parseInt(tokens[3].trim());
        String contact = tokens[4].trim();
        String email = tokens[5].trim();
        String dept = tokens[6].trim();
        String desig = tokens[7].trim();
        String joinDate = tokens[8].trim();

        double hourlyRate = 0.0;
        int hoursWorked = 0;
        String extra = tokens[9].trim();
        if (extra.contains(":")) {
            String[] parts = extra.split(":");
            hourlyRate = Double.parseDouble(parts[0].trim());
            hoursWorked = Integer.parseInt(parts[1].trim());
        }

        SalaryDetails salary = SalaryDetails.fromCsvTokens(tokens, 10);
        SalaryDeduction deduction = SalaryDeduction.fromCsvTokens(tokens, 16);

        return new PartTimeEmployee(id, name, age, contact, email, dept, desig, joinDate, salary, deduction, hourlyRate, hoursWorked);
    }
}
