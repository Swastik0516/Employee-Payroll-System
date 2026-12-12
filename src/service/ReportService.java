package service;

import model.Employee;
import model.PayrollRecord;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service providing high-level analytics and reporting using Java 8+ Streams and Lambdas.
 * Demonstrates:
 * - Module 7: Lambda Expressions and Functional Interfaces
 * - Module 7: Method References (ClassName::methodName)
 * - Module 7: Stream API pipeline methods:
 *   - filter(), map(), sorted(), distinct(), limit(), skip(), collect(), forEach()
 * - Module 7: Collectors.groupingBy(), Collectors.summarizingDouble()
 */
public class ReportService {

    private final EmployeeService employeeService;
    private final PayrollService payrollService;

    public ReportService(EmployeeService employeeService, PayrollService payrollService) {
        this.employeeService = employeeService;
        this.payrollService = payrollService;
    }

    /**
     * Finds and displays employees earning above a specified net salary threshold.
     * Demonstrates: filter(), sorted(), map(), forEach()
     */
    public void displayEmployeesEarningAbove(double threshold) {
        System.out.println("\n" + "=".repeat(95));
        System.out.printf("%60s\n", "EMPLOYEES EARNING ABOVE INR " + String.format("%.2f", threshold));
        System.out.println("=".repeat(95));

        List<Employee> results = employeeService.getAllEmployees().stream()
                .filter(e -> e.calculateNetSalary() >= threshold) // filter()
                .sorted(Comparator.comparingDouble(Employee::calculateNetSalary).reversed()) // sorted() + method reference
                .collect(Collectors.toList()); // collect()

        if (results.isEmpty()) {
            System.out.println("No employees found with net salary >= INR " + threshold);
        } else {
            printEmployeeTableHeader();
            results.forEach(this::printEmployeeTableRow); // forEach() + method reference
            System.out.println("-".repeat(95));
            System.out.printf("Total Count: %d employees\n", results.size());
        }
        System.out.println("=".repeat(95) + "\n");
    }

    /**
     * Filters and displays employees belonging to a specific department.
     * Demonstrates: filter(), sorted()
     */
    public void displayEmployeesByDepartment(String department) {
        System.out.println("\n" + "=".repeat(95));
        System.out.printf("%55s\n", "DEPARTMENT ROSTER: " + department.toUpperCase());
        System.out.println("=".repeat(95));

        List<Employee> deptEmployees = employeeService.getAllEmployees().stream()
                .filter(e -> e.getDepartment().equalsIgnoreCase(department.trim())) // filter()
                .sorted(Comparator.comparing(Employee::getName)) // sorted()
                .collect(Collectors.toList());

        if (deptEmployees.isEmpty()) {
            System.out.println("No employees found in department: " + department);
        } else {
            printEmployeeTableHeader();
            deptEmployees.forEach(this::printEmployeeTableRow);
            System.out.println("-".repeat(95));
            double deptTotalGross = deptEmployees.stream().mapToDouble(Employee::calculateGrossSalary).sum();
            double deptTotalNet = deptEmployees.stream().mapToDouble(Employee::calculateNetSalary).sum();
            System.out.printf("Staff Count: %d | Total Gross: INR %.2f | Total Net: INR %.2f\n",
                    deptEmployees.size(), deptTotalGross, deptTotalNet);
        }
        System.out.println("=".repeat(95) + "\n");
    }

    /**
     * Displays Top 5 Highest-Paid Employees in the organization.
     * Demonstrates: sorted(), limit(), collect()
     */
    public void displayTopHighestPaidEmployees(int count) {
        System.out.println("\n" + "=".repeat(95));
        System.out.printf("%60s\n", "TOP " + count + " HIGHEST-PAID EMPLOYEES");
        System.out.println("=".repeat(95));

        List<Employee> topEarners = employeeService.getAllEmployees().stream()
                .sorted(Comparator.comparingDouble(Employee::calculateNetSalary).reversed()) // sorted()
                .limit(count) // limit()
                .collect(Collectors.toList());

        if (topEarners.isEmpty()) {
            System.out.println("No employee records available.");
        } else {
            printEmployeeTableHeader();
            topEarners.forEach(this::printEmployeeTableRow);
        }
        System.out.println("=".repeat(95) + "\n");
    }

    /**
     * Displays Mid-tier earners by demonstrating skip() and limit().
     * Skips the top N earners and displays the next M employees.
     * Demonstrates: skip(), limit()
     */
    public void displayMidTierEmployees(int skipTop, int displayCount) {
        System.out.println("\n" + "=".repeat(95));
        System.out.printf("%65s\n", "MID-TIER SALARY ROSTER (SKIPPED TOP " + skipTop + ", SHOWING " + displayCount + ")");
        System.out.println("=".repeat(95));

        List<Employee> midTier = employeeService.getAllEmployees().stream()
                .sorted(Comparator.comparingDouble(Employee::calculateNetSalary).reversed())
                .skip(skipTop)      // skip()
                .limit(displayCount)// limit()
                .collect(Collectors.toList());

        if (midTier.isEmpty()) {
            System.out.println("No employees in the specified bracket.");
        } else {
            printEmployeeTableHeader();
            midTier.forEach(this::printEmployeeTableRow);
        }
        System.out.println("=".repeat(95) + "\n");
    }

    /**
     * Generates comprehensive Department-wise payroll summaries.
     * Demonstrates: Collectors.groupingBy(), Collectors.summarizingDouble()
     */
    public void displayDepartmentWiseSummary() {
        System.out.println("\n" + "=".repeat(95));
        System.out.printf("%58s\n", "DEPARTMENT-WISE SALARY ANALYTICS");
        System.out.println("=".repeat(95));

        Map<String, DoubleSummaryStatistics> deptStats = employeeService.getAllEmployees().stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment, // groupingBy()
                        Collectors.summarizingDouble(Employee::calculateNetSalary) // summarizingDouble()
                ));

        if (deptStats.isEmpty()) {
            System.out.println("No employee data available.");
            return;
        }

        System.out.printf("%-18s | %5s | %13s | %13s | %13s | %13s\n",
                "Department", "Count", "Total Payout", "Average Payout", "Min Payout", "Max Payout");
        System.out.println("-".repeat(95));

        deptStats.forEach((dept, stats) -> {
            System.out.printf("%-18s | %5d | INR %10.2f | INR %10.2f | INR %10.2f | INR %10.2f\n",
                    dept, stats.getCount(), stats.getSum(), stats.getAverage(), stats.getMin(), stats.getMax());
        });

        System.out.println("-".repeat(95));
        double grandTotal = employeeService.getAllEmployees().stream()
                .mapToDouble(Employee::calculateNetSalary).sum();
        System.out.printf("%-18s | %5d | INR %10.2f\n", "ALL DEPARTMENTS", employeeService.getEmployeeCount(), grandTotal);
        System.out.println("=".repeat(95) + "\n");
    }

    /**
     * Displays all distinct job designations in the company.
     * Demonstrates: map(), distinct(), sorted(), collect()
     */
    public void displayDistinctDesignations() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("       DISTINCT COMPANY DESIGNATIONS");
        System.out.println("=".repeat(50));

        List<String> designations = employeeService.getAllEmployees().stream()
                .map(Employee::getDesignation)  // map()
                .distinct()                    // distinct()
                .sorted()                      // sorted()
                .collect(Collectors.toList());

        for (int i = 0; i < designations.size(); i++) {
            System.out.printf("%2d. %s\n", (i + 1), designations.get(i));
        }
        System.out.println("=".repeat(50) + "\n");
    }

    /**
     * Identifies the single Highest and Lowest paid employees in the enterprise.
     * Demonstrates: Stream.max(), Stream.min(), Optional handling
     */
    public void displayOutlierEarners() {
        List<Employee> list = employeeService.getAllEmployees();
        if (list.isEmpty()) {
            System.out.println("No employee records found.");
            return;
        }

        Optional<Employee> maxEarner = list.stream()
                .max(Comparator.comparingDouble(Employee::calculateNetSalary));

        Optional<Employee> minEarner = list.stream()
                .min(Comparator.comparingDouble(Employee::calculateNetSalary));

        System.out.println("\n" + "=".repeat(70));
        System.out.println("             SALARY SPECTRUM EXTREMES");
        System.out.println("=".repeat(70));

        maxEarner.ifPresent(e -> System.out.printf("HIGHEST EARNER: [%s] %s (%s, %s)\n  -> Net Pay: INR %.2f (Gross: INR %.2f)\n",
                e.getEmployeeId(), e.getName(), e.getDepartment(), e.getDesignation(),
                e.calculateNetSalary(), e.calculateGrossSalary()));

        System.out.println("-".repeat(70));

        minEarner.ifPresent(e -> System.out.printf("LOWEST EARNER : [%s] %s (%s, %s)\n  -> Net Pay: INR %.2f (Gross: INR %.2f)\n",
                e.getEmployeeId(), e.getName(), e.getDepartment(), e.getDesignation(),
                e.calculateNetSalary(), e.calculateGrossSalary()));

        System.out.println("=".repeat(70) + "\n");
    }

    // Table formatting helpers
    private void printEmployeeTableHeader() {
        System.out.printf("%-8s | %-18s | %-10s | %-14s | %-16s | %10s | %10s\n",
                "ID", "Name", "Type", "Department", "Designation", "Gross Pay", "Net Pay");
        System.out.println("-".repeat(95));
    }

    private void printEmployeeTableRow(Employee e) {
        System.out.printf("%-8s | %-18s | %-10s | %-14s | %-16s | %10.2f | %10.2f\n",
                e.getEmployeeId(), e.getName(), e.getEmployeeType(), e.getDepartment(),
                e.getDesignation(), e.calculateGrossSalary(), e.calculateNetSalary());
    }
}
