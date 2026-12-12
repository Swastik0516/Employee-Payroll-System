package service;

import interfaces.PayrollCalculator;
import model.SalaryDeduction;
import model.SalaryDetails;

/**
 * Service providing salary calculation business logic.
 * Demonstrates:
 * - Module 1: Implementation of PayrollCalculator Interface
 * - Module 1: Polymorphism, Method Overriding
 * - Module 2: Arithmetic precision and rounding
 */
public class SalaryCalculationService implements PayrollCalculator {

    @Override
    public double calculateGrossSalary(double basicSalary, SalaryDetails allowances) {
        if (allowances == null) {
            return Math.max(0.0, basicSalary);
        }
        double totalAllowances = allowances.getHra()
                + allowances.getDa()
                + allowances.getTa()
                + allowances.getMedicalAllowance()
                + allowances.getOtherAllowances();
        return Math.round((basicSalary + totalAllowances) * 100.0) / 100.0;
    }

    @Override
    public double calculateTotalDeductions(double grossSalary, double basicSalary, SalaryDeduction deductions) {
        if (deductions == null) {
            return 0.0;
        }
        double total = deductions.getProvidentFund()
                + deductions.getProfessionalTax()
                + deductions.getIncomeTax()
                + deductions.getOtherDeductions();
        return Math.round(total * 100.0) / 100.0;
    }

    @Override
    public double calculateNetSalary(double grossSalary, double totalDeductions) {
        // Overrides default method with rounding guarantee
        return Math.max(0.0, Math.round((grossSalary - totalDeductions) * 100.0) / 100.0);
    }
}
