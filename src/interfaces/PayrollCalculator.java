package interfaces;

import model.SalaryDetails;
import model.SalaryDeduction;

/**
 * Interface defining contract for salary and deduction computations.
 * Demonstrates:
 * - Module 1: Interfaces, Polymorphism, Abstraction
 * - Module 1: Default and Static interface methods (Java 8+)
 */
public interface PayrollCalculator {

    /**
     * Standard statutory rates used as baseline defaults for calculation.
     */
    double STANDARD_PF_RATE = 0.12;          // 12% of Basic Salary
    double STANDARD_PROF_TAX_SLAB_LIMIT = 15000.0;
    double STANDARD_PROF_TAX = 200.0;        // Flat INR 200/month above limit

    /**
     * Calculates the Gross Salary of an employee.
     * Gross Salary = Basic Salary + HRA + DA + TA + Medical + Other Allowances
     *
     * @param basicSalary base salary amount
     * @param allowances  allowance components
     * @return calculated gross salary
     */
    double calculateGrossSalary(double basicSalary, SalaryDetails allowances);

    /**
     * Calculates the Total Deductions of an employee.
     * Total Deductions = PF + Professional Tax + Income Tax + Other Deductions
     *
     * @param grossSalary gross salary for tax computations
     * @param basicSalary basic salary for PF computations
     * @param deductions  deduction components
     * @return total deductions amount
     */
    double calculateTotalDeductions(double grossSalary, double basicSalary, SalaryDeduction deductions);

    /**
     * Calculates the Net Salary of an employee.
     * Net Salary = Gross Salary - Total Deductions
     *
     * @param grossSalary      gross earnings
     * @param totalDeductions  total withholdings
     * @return net payable salary
     */
    default double calculateNetSalary(double grossSalary, double totalDeductions) {
        return Math.max(0.0, grossSalary - totalDeductions);
    }

    /**
     * Static helper method to estimate monthly income tax based on simplified Indian tax slabs.
     * Demonstrates static method in an interface.
     *
     * @param annualGross estimated annual gross salary
     * @return monthly income tax deduction
     */
    static double estimateMonthlyIncomeTax(double annualGross) {
        double annualTax = 0.0;
        if (annualGross <= 300000) {
            annualTax = 0.0;
        } else if (annualGross <= 700000) {
            annualTax = (annualGross - 300000) * 0.05;
        } else if (annualGross <= 1000000) {
            annualTax = (400000 * 0.05) + ((annualGross - 700000) * 0.10);
        } else if (annualGross <= 1500000) {
            annualTax = (400000 * 0.05) + (300000 * 0.10) + ((annualGross - 1000000) * 0.15);
        } else {
            annualTax = (400000 * 0.05) + (300000 * 0.10) + (500000 * 0.15) + ((annualGross - 1500000) * 0.20);
        }
        return Math.round((annualTax / 12.0) * 100.0) / 100.0;
    }
}
