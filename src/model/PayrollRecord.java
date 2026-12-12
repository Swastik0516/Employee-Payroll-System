package model;

import interfaces.Identifiable;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Immutable historical snapshot of an employee's processed payroll for a specific month and year.
 * Demonstrates:
 * - Module 1: Encapsulation, Constructors, Identifiable interface
 * - Module 2: StringBuilder for high-performance formatted salary slip creation
 * - Module 2: String formatting and alignment
 * - Module 8: Serialization & CSV persistence
 */
public class PayrollRecord implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private String recordId;
    private String employeeId;
    private String employeeName;
    private String department;
    private String designation;
    private int month;
    private int year;

    // Salary breakdown
    private double basicSalary;
    private double hra;
    private double da;
    private double ta;
    private double medicalAllowance;
    private double otherAllowances;
    private double grossSalary;

    // Deductions breakdown
    private double providentFund;
    private double professionalTax;
    private double incomeTax;
    private double otherDeductions;
    private double totalDeductions;

    // Final Net Salary
    private double netSalary;
    private String paymentDate; // Format: YYYY-MM-DD
    private String paymentStatus;

    public PayrollRecord(String employeeId, String employeeName, String department,
                         String designation, int month, int year, double basicSalary,
                         double hra, double da, double ta, double medicalAllowance,
                         double otherAllowances, double grossSalary, double providentFund,
                         double professionalTax, double incomeTax, double otherDeductions,
                         double totalDeductions, double netSalary, String paymentDate,
                         String paymentStatus) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.department = department;
        this.designation = designation;
        this.month = month;
        this.year = year;
        this.recordId = String.format("PAY_%04d%02d_%s", year, month, employeeId);

        this.basicSalary = basicSalary;
        this.hra = hra;
        this.da = da;
        this.ta = ta;
        this.medicalAllowance = medicalAllowance;
        this.otherAllowances = otherAllowances;
        this.grossSalary = grossSalary;

        this.providentFund = providentFund;
        this.professionalTax = professionalTax;
        this.incomeTax = incomeTax;
        this.otherDeductions = otherDeductions;
        this.totalDeductions = totalDeductions;

        this.netSalary = netSalary;
        this.paymentDate = (paymentDate != null) ? paymentDate : LocalDate.now().toString();
        this.paymentStatus = (paymentStatus != null) ? paymentStatus : "PAID";
    }

    /**
     * Factory constructor from an Employee instance and target month/year.
     */
    public static PayrollRecord createFromEmployee(Employee emp, int month, int year) {
        SalaryDetails sd = emp.getSalaryDetails();
        SalaryDeduction dd = emp.getSalaryDeduction();

        double basic = (emp instanceof PartTimeEmployee) ? emp.calculateGrossSalary() - sd.getTotalAllowances() : sd.getBasicSalary();
        double hra = sd.getHra();
        double da = sd.getDa();
        double ta = sd.getTa();
        double med = sd.getMedicalAllowance();
        double otherAll = sd.getOtherAllowances();
        double gross = emp.calculateGrossSalary();

        double pf = dd.getProvidentFund();
        double pt = dd.getProfessionalTax();
        double it = dd.getIncomeTax();
        double otherDed = dd.getOtherDeductions();
        double totalDed = dd.getTotalDeductions();

        double net = emp.calculateNetSalary();
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        return new PayrollRecord(
                emp.getEmployeeId(), emp.getName(), emp.getDepartment(), emp.getDesignation(),
                month, year, basic, hra, da, ta, med, otherAll, gross,
                pf, pt, it, otherDed, totalDed, net, today, "PROCESSED_PAID"
        );
    }

    @Override
    public String getId() {
        return this.recordId;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getDepartment() {
        return department;
    }

    public String getDesignation() {
        return designation;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }

    public String getMonthYearKey() {
        return String.format("%04d-%02d", year, month);
    }

    public double getBasicSalary() {
        return basicSalary;
    }

    public double getHra() {
        return hra;
    }

    public double getDa() {
        return da;
    }

    public double getTa() {
        return ta;
    }

    public double getMedicalAllowance() {
        return medicalAllowance;
    }

    public double getOtherAllowances() {
        return otherAllowances;
    }

    public double getGrossSalary() {
        return grossSalary;
    }

    public double getProvidentFund() {
        return providentFund;
    }

    public double getProfessionalTax() {
        return professionalTax;
    }

    public double getIncomeTax() {
        return incomeTax;
    }

    public double getOtherDeductions() {
        return otherDeductions;
    }

    public double getTotalDeductions() {
        return totalDeductions;
    }

    public double getNetSalary() {
        return netSalary;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    /**
     * Generates a beautifully formatted official salary slip using StringBuilder.
     * Demonstrates: Module 2 (StringBuilder & String formatting)
     */
    public String toFormattedSalarySlip() {
        StringBuilder sb = new StringBuilder();
        String line = "================================================================================";
        String subLine = "--------------------------------------------------------------------------------";

        sb.append(line).append("\n");
        sb.append(String.format("%48s\n", Employee.COMPANY_NAME));
        sb.append(String.format("%45s\n", "OFFICIAL SALARY SLIP"));
        sb.append(String.format("%46s\n", "PAY PERIOD: " + String.format("%02d/%04d", month, year)));
        sb.append(line).append("\n");

        sb.append(String.format(" Slip Ref ID : %-25s | Payment Date : %s\n", recordId, paymentDate));
        sb.append(String.format(" Employee ID : %-25s | Status       : %s\n", employeeId, paymentStatus));
        sb.append(String.format(" Name        : %-25s | Department   : %s\n", employeeName, department));
        sb.append(String.format(" Designation : %-25s |\n", designation));
        sb.append(subLine).append("\n");

        sb.append(String.format(" %-36s | %-37s \n", "EARNINGS & ALLOWANCES", "DEDUCTIONS & TAXES"));
        sb.append(subLine).append("\n");

        sb.append(String.format(" %-24s : INR %10.2f | %-24s : INR %10.2f\n",
                "Basic Salary", basicSalary, "Provident Fund (PF)", providentFund));
        sb.append(String.format(" %-24s : INR %10.2f | %-24s : INR %10.2f\n",
                "House Rent Allow (HRA)", hra, "Professional Tax", professionalTax));
        sb.append(String.format(" %-24s : INR %10.2f | %-24s : INR %10.2f\n",
                "Dearness Allow (DA)", da, "Income Tax (TDS)", incomeTax));
        sb.append(String.format(" %-24s : INR %10.2f | %-24s : INR %10.2f\n",
                "Travel Allow (TA)", ta, "Other Deductions", otherDeductions));
        sb.append(String.format(" %-24s : INR %10.2f |\n",
                "Medical Allowance", medicalAllowance));
        sb.append(String.format(" %-24s : INR %10.2f |\n",
                "Other Allowances", otherAllowances));

        sb.append(subLine).append("\n");
        sb.append(String.format(" %-24s : INR %10.2f | %-24s : INR %10.2f\n",
                "TOTAL GROSS EARNINGS", grossSalary, "TOTAL DEDUCTIONS", totalDeductions));
        sb.append(line).append("\n");

        sb.append(String.format(" >>> NET PAYABLE SALARY : INR %10.2f <<<\n", netSalary));
        sb.append(line).append("\n");
        sb.append(" Note: This is an electronically generated salary slip and requires no signature.\n");
        sb.append(" Apex Global Technologies Ltd. - Human Resources & Payroll Dept.\n");
        sb.append(line).append("\n");

        return sb.toString();
    }

    /**
     * Converts to CSV record for file storage.
     */
    public String toCsv() {
        return String.format("%s,%s,%s,%s,%s,%d,%d,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%s,%s",
                recordId, employeeId, employeeName, department, designation,
                month, year, basicSalary, hra, da, ta, medicalAllowance, otherAllowances,
                grossSalary, providentFund, professionalTax, incomeTax, otherDeductions,
                totalDeductions, netSalary, paymentDate, paymentStatus);
    }

    public static PayrollRecord fromCsvTokens(String[] tokens) {
        String recordId = tokens[0].trim();
        String empId = tokens[1].trim();
        String name = tokens[2].trim();
        String dept = tokens[3].trim();
        String desig = tokens[4].trim();
        int month = Integer.parseInt(tokens[5].trim());
        int year = Integer.parseInt(tokens[6].trim());

        double basic = Double.parseDouble(tokens[7].trim());
        double hra = Double.parseDouble(tokens[8].trim());
        double da = Double.parseDouble(tokens[9].trim());
        double ta = Double.parseDouble(tokens[10].trim());
        double med = Double.parseDouble(tokens[11].trim());
        double otherAll = Double.parseDouble(tokens[12].trim());
        double gross = Double.parseDouble(tokens[13].trim());

        double pf = Double.parseDouble(tokens[14].trim());
        double pt = Double.parseDouble(tokens[15].trim());
        double it = Double.parseDouble(tokens[16].trim());
        double otherDed = Double.parseDouble(tokens[17].trim());
        double totalDed = Double.parseDouble(tokens[18].trim());
        double net = Double.parseDouble(tokens[19].trim());

        String payDate = tokens[20].trim();
        String status = tokens[21].trim();

        PayrollRecord pr = new PayrollRecord(empId, name, dept, desig, month, year,
                basic, hra, da, ta, med, otherAll, gross,
                pf, pt, it, otherDed, totalDed, net, payDate, status);
        return pr;
    }

    @Override
    public String toString() {
        return String.format("[%s] EMP: %-7s | %-15s | %02d/%04d | Gross: %9.2f | Deductions: %8.2f | Net: %9.2f",
                recordId, employeeId, employeeName, month, year, grossSalary, totalDeductions, netSalary);
    }
}
