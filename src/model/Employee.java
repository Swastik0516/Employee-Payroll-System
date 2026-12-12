package model;

import interfaces.Identifiable;
import java.io.Serializable;
import java.util.Objects;

/**
 * Abstract base class representing a generic employee in the enterprise.
 * Demonstrates:
 * - Module 1: Abstract Classes, Abstraction, Polymorphism
 * - Module 1: Static variables and static methods
 * - Module 1: Constructors, 'this' keyword, Encapsulation
 * - Module 4: Comparable interface implementation (natural ordering by ID)
 * - Module 7: Identifiable functional interface implementation
 */
public abstract class Employee implements Comparable<Employee>, Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    // Static variables shared across all instances
    public static final String COMPANY_NAME = "Apex Global Technologies Ltd.";
    private static int totalEmployeeCount = 0;

    // Encapsulated instance attributes
    private String employeeId;
    private String name;
    private int age;
    private String contactNumber;
    private String email;
    private String department;
    private String designation;
    private String joiningDate; // Format: YYYY-MM-DD
    private SalaryDetails salaryDetails;
    private SalaryDeduction salaryDeduction;

    /**
     * Parameterized Constructor.
     */
    public Employee(String employeeId, String name, int age, String contactNumber,
                    String email, String department, String designation, String joiningDate,
                    SalaryDetails salaryDetails, SalaryDeduction salaryDeduction) {
        this.employeeId = (employeeId != null) ? employeeId.trim().toUpperCase() : "";
        this.name = (name != null) ? name.trim() : "";
        this.age = age;
        this.contactNumber = (contactNumber != null) ? contactNumber.trim() : "";
        this.email = (email != null) ? email.trim().toLowerCase() : "";
        this.department = (department != null) ? department.trim() : "";
        this.designation = (designation != null) ? designation.trim() : "";
        this.joiningDate = (joiningDate != null) ? joiningDate.trim() : "";
        this.salaryDetails = (salaryDetails != null) ? salaryDetails : new SalaryDetails();
        this.salaryDeduction = (salaryDeduction != null) ? salaryDeduction : new SalaryDeduction();

        // Increment static counter
        totalEmployeeCount++;
    }

    // Static methods
    public static int getTotalEmployeeCount() {
        return totalEmployeeCount;
    }

    public static void setTotalEmployeeCount(int count) {
        totalEmployeeCount = Math.max(0, count);
    }

    // Abstract methods to be overridden by subclasses (Polymorphism)
    public abstract String getEmployeeType();
    public abstract double calculateGrossSalary();
    public abstract double calculateNetSalary();
    public abstract String toCsv();

    // Standard Identifiable interface implementation
    @Override
    public String getId() {
        return this.employeeId;
    }

    // Module 4: Comparable implementation - sorts naturally by employee ID
    @Override
    public int compareTo(Employee other) {
        if (other == null) return 1;
        return this.employeeId.compareToIgnoreCase(other.employeeId);
    }

    // Encapsulation: Getters and Setters
    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = (employeeId != null) ? employeeId.trim().toUpperCase() : "";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = (name != null) ? name.trim() : "";
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = (contactNumber != null) ? contactNumber.trim() : "";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = (email != null) ? email.trim().toLowerCase() : "";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = (department != null) ? department.trim() : "";
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = (designation != null) ? designation.trim() : "";
    }

    public String getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(String joiningDate) {
        this.joiningDate = (joiningDate != null) ? joiningDate.trim() : "";
    }

    public SalaryDetails getSalaryDetails() {
        return salaryDetails;
    }

    public void setSalaryDetails(SalaryDetails salaryDetails) {
        this.salaryDetails = salaryDetails;
    }

    public SalaryDeduction getSalaryDeduction() {
        return salaryDeduction;
    }

    public void setSalaryDeduction(SalaryDeduction salaryDeduction) {
        this.salaryDeduction = salaryDeduction;
    }

    public double getBasicSalary() {
        return (salaryDetails != null) ? salaryDetails.getBasicSalary() : 0.0;
    }

    public double getTotalAllowances() {
        return (salaryDetails != null) ? salaryDetails.getTotalAllowances() : 0.0;
    }

    public double getTotalDeductions() {
        return (salaryDeduction != null) ? salaryDeduction.getTotalDeductions() : 0.0;
    }

    // Formatted multi-line summary
    public String getFormattedDetails() {
        return String.format(
                "ID          : %s\n" +
                "Name        : %s\n" +
                "Type        : %s\n" +
                "Age         : %d\n" +
                "Department  : %s\n" +
                "Designation : %s\n" +
                "Contact     : %s\n" +
                "Email       : %s\n" +
                "Joined      : %s\n" +
                "Basic Pay   : INR %.2f\n" +
                "Gross Pay   : INR %.2f\n" +
                "Deductions  : INR %.2f\n" +
                "Net Pay     : INR %.2f",
                employeeId, name, getEmployeeType(), age, department, designation,
                contactNumber, email, joiningDate, getBasicSalary(),
                calculateGrossSalary(), getTotalDeductions(), calculateNetSalary()
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return Objects.equals(employeeId, employee.employeeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(employeeId);
    }

    @Override
    public String toString() {
        return String.format("[%s] %-18s | %-12s | %-15s | Basic: %.2f | Net: %.2f",
                employeeId, name, department, designation, getBasicSalary(), calculateNetSalary());
    }
}
