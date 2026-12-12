import exceptions.DuplicateEmployeeException;
import exceptions.InvalidSalaryException;
import exceptions.PayrollAlreadyProcessedException;
import model.Employee;
import model.FullTimeEmployee;
import model.SalaryDeduction;
import model.SalaryDetails;
import service.EmployeeService;
import service.PayrollService;
import service.ReportService;
import storage.FileDataManager;
import utils.InputValidator;

import java.io.File;
import java.nio.file.Files;
import java.time.Year;
import java.util.List;
import java.util.ArrayList;

/** Dependency-free regression checks. Run with: java -cp bin TestPayroll */
public final class TestPayroll {
    private static int checks;

    public static void main(String[] args) throws Exception {
        File testData = Files.createTempDirectory("employee-payroll-test-").toFile();
        List<model.PayrollRecord> generatedRecords = new ArrayList<>();
        try {
            FileDataManager files = new FileDataManager(testData);
            EmployeeService employees = new EmployeeService(files);
            PayrollService payroll = new PayrollService(employees, files);
            String id = "T" + Long.toString(System.nanoTime(), 36).toUpperCase();
            Employee employee = sampleEmployee(id);

            employees.addEmployee(employee);
            check(employees.getEmployeeById(id).isPresent(), "employee registration and search");
            expect(DuplicateEmployeeException.class, () -> employees.addEmployee(employee), "duplicate ID rejected");

            Employee changed = sampleEmployee(id);
            changed.setDepartment("Testing");
            check(employees.updateEmployee(changed), "employee update");
            check("Testing".equals(employees.getEmployeeById(id).get().getDepartment()), "updated record is searchable");

            check(close(employee.calculateGrossSalary(), 1400.0), "gross salary calculation");
            check(close(employee.calculateNetSalary(), 1250.0), "net salary calculation");
            expect(InvalidSalaryException.class, () -> InputValidator.validatePositiveSalary(-1, "Basic"), "negative salary rejected");
            expect(InvalidSalaryException.class, () -> InputValidator.validatePositiveSalary(0, "Basic"), "zero basic salary rejected");

            employees.saveToDisk();
            EmployeeService reloaded = new EmployeeService(files);
            check(reloaded.getEmployeeById(id).isPresent(), "employee file save and reload");

            int month = 1;
            int year = Math.min(2100, Year.now().getValue() + 50);
            List<model.PayrollRecord> records = payroll.generateMonthlyPayroll(month, year, false);
            generatedRecords.addAll(records);
            check(!records.isEmpty(), "monthly payroll generated");
            check(payroll.getPayrollRecordsForMonth(month, year).size() == records.size(), "payroll history updated");
            expect(PayrollAlreadyProcessedException.class,
                    () -> payroll.generateMonthlyPayroll(month, year, false), "duplicate monthly payroll rejected");

            List<model.PayrollRecord> concurrentRecords = payroll.generateMonthlyPayroll(2, year, true);
            generatedRecords.addAll(concurrentRecords);
            check(concurrentRecords.size() == records.size(), "multithreaded payroll generated a complete batch");

            ReportService reports = new ReportService(reloaded, payroll);
            reports.displayDepartmentWiseSummary();
            check(reports != null, "salary summary report generated");
            check(employees.deleteEmployee(id), "employee deletion");
            check(!employees.getEmployeeById(id).isPresent(), "deleted employee removed from index");
            System.out.println("PASS: " + checks + " payroll checks passed.");
        } finally {
            for (model.PayrollRecord record : generatedRecords) {
                File slip = new File("salary_slips", String.format("SalarySlip_%s_%02d_%04d.txt",
                        record.getEmployeeId(), record.getMonth(), record.getYear()));
                Files.deleteIfExists(slip.toPath());
            }
            removeTree(testData);
        }
    }

    private static Employee sampleEmployee(String id) throws InvalidSalaryException {
        return new FullTimeEmployee(id, "Test Employee", 30, "1234567890", "test@example.com",
                "Engineering", "Developer", "2024-01-01",
                SalaryDetails.createValidated(1000, 200, 100, 50, 25, 25),
                SalaryDeduction.createValidated(100, 20, 10, 20), 0);
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError("Failed: " + label);
        checks++;
    }

    private static boolean close(double actual, double expected) {
        return Math.abs(actual - expected) < 0.001;
    }

    private static void expect(Class<? extends Throwable> type, ThrowingAction action, String label) throws Exception {
        try {
            action.run();
        } catch (Throwable error) {
            if (type.isInstance(error)) {
                checks++;
                return;
            }
            throw new AssertionError("Failed: " + label + " (got " + error + ")", error);
        }
        throw new AssertionError("Failed: " + label + " (no exception thrown)");
    }

    private static void removeTree(File file) throws Exception {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) for (File child : children) removeTree(child);
        }
        Files.deleteIfExists(file.toPath());
    }

    private interface ThrowingAction { void run() throws Exception; }
}
