package utils;

import model.PayrollRecord;
import java.util.*;

/**
 * Demonstrates Module 2: Multidimensional Arrays (2D arrays).
 * Builds a multi-column departmental or monthly salary breakdown matrix,
 * computing row totals, column totals, and cross-tabulations using traditional 2D arrays.
 */
public final class MatrixReportUtil {

    private MatrixReportUtil() {}

    /**
     * Column indices for the 2D salary matrix:
     * 0: Basic, 1: HRA, 2: DA, 3: TA, 4: Medical, 5: Other Allowances,
     * 6: Gross, 7: PF, 8: PT, 9: IT, 10: Other Deductions, 11: Total Deductions, 12: Net Salary
     */
    public static final String[] METRIC_HEADERS = {
            "Basic", "HRA", "DA", "TA", "Medical", "OtherAll",
            "Gross", "PF", "ProfTax", "IncTax", "OtherDed", "TotalDed", "NetSalary"
    };

    /**
     * Constructs and displays a 2D Departmental Payroll Summary Matrix.
     * Demonstrates nested array iteration, row/col matrix indexing, and String formatting.
     *
     * @param records list of monthly payroll records
     */
    public static void displayDepartmentalMatrix(List<PayrollRecord> records) {
        if (records == null || records.isEmpty()) {
            System.out.println("[Notice] No payroll records available to generate departmental matrix.");
            return;
        }

        // 1. Discover unique departments (Insertion ordered using LinkedHashSet)
        Set<String> deptSet = new LinkedHashSet<>();
        for (PayrollRecord r : records) {
            deptSet.add(r.getDepartment());
        }
        List<String> departments = new ArrayList<>(deptSet);
        int numRows = departments.size();
        int numCols = METRIC_HEADERS.length;

        // 2. Multidimensional array: double[numRows][numCols]
        double[][] matrix = new double[numRows][numCols];

        // 3. Populate matrix using nested loops and calculations
        for (int i = 0; i < numRows; i++) {
            String currentDept = departments.get(i);
            for (PayrollRecord r : records) {
                if (r.getDepartment().equalsIgnoreCase(currentDept)) {
                    matrix[i][0]  += r.getBasicSalary();
                    matrix[i][1]  += r.getHra();
                    matrix[i][2]  += r.getDa();
                    matrix[i][3]  += r.getTa();
                    matrix[i][4]  += r.getMedicalAllowance();
                    matrix[i][5]  += r.getOtherAllowances();
                    matrix[i][6]  += r.getGrossSalary();
                    matrix[i][7]  += r.getProvidentFund();
                    matrix[i][8]  += r.getProfessionalTax();
                    matrix[i][9]  += r.getIncomeTax();
                    matrix[i][10] += r.getOtherDeductions();
                    matrix[i][11] += r.getTotalDeductions();
                    matrix[i][12] += r.getNetSalary();
                }
            }
        }

        // 4. Calculate Column Totals using array manipulation
        double[] columnTotals = new double[numCols];
        for (int col = 0; col < numCols; col++) {
            double sum = 0.0;
            for (int row = 0; row < numRows; row++) {
                sum += matrix[row][col];
            }
            columnTotals[col] = sum;
        }

        // 5. Print 2D Matrix Report
        System.out.println("\n" + "=".repeat(120));
        System.out.printf("%65s\n", "DEPARTMENTAL PAYROLL 2D MATRIX BREAKDOWN");
        System.out.println("=".repeat(120));

        // Print header
        System.out.printf("%-15s | %10s | %10s | %10s | %10s | %10s | %10s | %10s | %10s | %10s\n",
                "Department", "Basic", "Allowances", "Gross", "PF", "ProfTax", "IncomeTax", "TotalDed", "Net Salary", "Emp Count");
        System.out.println("-".repeat(120));

        // Iterate through rows and print
        for (int row = 0; row < numRows; row++) {
            String dept = departments.get(row);
            double basic = matrix[row][0];
            double totalAllow = matrix[row][1] + matrix[row][2] + matrix[row][3] + matrix[row][4] + matrix[row][5];
            double gross = matrix[row][6];
            double pf = matrix[row][7];
            double pt = matrix[row][8];
            double it = matrix[row][9];
            double totalDed = matrix[row][11];
            double net = matrix[row][12];

            // Count employees in this dept
            long count = records.stream().filter(r -> r.getDepartment().equalsIgnoreCase(dept)).count();

            System.out.printf("%-15s | %10.2f | %10.2f | %10.2f | %10.2f | %10.2f | %10.2f | %10.2f | %10.2f | %10d\n",
                    dept, basic, totalAllow, gross, pf, pt, it, totalDed, net, count);
        }

        System.out.println("-".repeat(120));
        // Print Column Totals
        double totalAllowSum = columnTotals[1] + columnTotals[2] + columnTotals[3] + columnTotals[4] + columnTotals[5];
        System.out.printf("%-15s | %10.2f | %10.2f | %10.2f | %10.2f | %10.2f | %10.2f | %10.2f | %10.2f | %10d\n",
                "GRAND TOTAL",
                columnTotals[0], totalAllowSum, columnTotals[6],
                columnTotals[7], columnTotals[8], columnTotals[9],
                columnTotals[11], columnTotals[12], records.size());
        System.out.println("=".repeat(120) + "\n");
    }
}
