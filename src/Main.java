import exceptions.DuplicateEmployeeException;
import exceptions.InvalidEmployeeException;
import exceptions.InvalidSalaryException;
import exceptions.PayrollAlreadyProcessedException;
import model.*;
import service.EmployeeService;
import service.PayrollService;
import service.ReportService;
import service.SalaryCalculationService;
import storage.FileDataManager;
import utils.EmployeeSorter;
import utils.InputValidator;
import utils.MatrixReportUtil;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

/**
 * Main interactive console entry point for Employee Payroll Management System.
 * Fully developed in Core Java without any external framework or SQL dependencies.
 *
 * Demonstrates:
 * - Module 1: OOP (Inheritance, Polymorphism, Encapsulation, Abstraction, Interfaces)
 * - Module 2: Arrays (Multidimensional 2D array matrix), Strings, Wrapper Classes
 * - Module 3: Exception Handling (try-catch-finally, multi-catch, custom checked exceptions)
 * - Module 4: Collections Framework (ArrayList, LinkedList, HashSet, LinkedHashSet, TreeSet, HashMap, LinkedHashMap, TreeMap, Queue, Iterator, ListIterator, Comparable, Comparator)
 * - Module 5: Multithreading (Producer-Consumer queue, Runnable, Thread lifecycle, Synchronized blocks, wait/notify)
 * - Module 7: Lambda Expressions, Stream API, Generics
 * - Module 8: Java File Handling (Character Streams, Byte Streams, CSV Import/Export, Formatted Salary Slips)
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static FileDataManager fileDataManager;
    private static EmployeeService employeeService;
    private static PayrollService payrollService;
    private static ReportService reportService;
    private static SalaryCalculationService salaryCalculationService;

    public static void main(String[] args) {
        initializeSystem();
        runMainMenu();
    }

    private static void initializeSystem() {
        System.out.println("================================================================================");
        System.out.println("         INITIALIZING ENTERPRISE PAYROLL SYSTEM (CORE JAVA ENGINE)               ");
        System.out.println("================================================================================");

        fileDataManager = new FileDataManager();
        employeeService = new EmployeeService(fileDataManager);
        payrollService = new PayrollService(employeeService, fileDataManager);
        salaryCalculationService = new SalaryCalculationService();
        reportService = new ReportService(employeeService, payrollService);

        System.out.printf("[System Ready] Loaded %d active employees and %d historical payroll records.\n",
                employeeService.getEmployeeCount(), payrollService.getAllPayrollRecords().size());
        System.out.println("Data Storage: Java File Handling (Character & Byte Streams, No DB Required)");
        System.out.println("================================================================================\n");
    }

    private static void runMainMenu() {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readIntChoice("Enter your choice (1-9): ", 1, 9);
            System.out.println();

            switch (choice) {
                case 1:
                    handleEmployeeManagement();
                    break;
                case 2:
                    handleSalaryManagement();
                    break;
                case 3:
                    handleGenerateMonthlyPayroll();
                    break;
                case 4:
                    handleViewPayrollRecords();
                    break;
                case 5:
                    handleGenerateSalarySlip();
                    break;
                case 6:
                    handleSearchEmployee();
                    break;
                case 7:
                    handleEmployeeSalaryReports();
                    break;
                case 8:
                    handleImportExportAndBackups();
                    break;
                case 9:
                    running = false;
                    exitApplication();
                    break;
                default:
                    System.out.println("[Error] Invalid selection. Please enter a number between 1 and 9.");
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("========================================");
        System.out.println("       EMPLOYEE PAYROLL SYSTEM          ");
        System.out.println("========================================");
        System.out.println(" 1. Employee Management");
        System.out.println(" 2. Salary Management");
        System.out.println(" 3. Generate Monthly Payroll");
        System.out.println(" 4. View Payroll Records");
        System.out.println(" 5. Generate Salary Slip");
        System.out.println(" 6. Search Employee");
        System.out.println(" 7. Employee Salary Reports (Stream API)");
        System.out.println(" 8. Import/Export CSV & Backups");
        System.out.println(" 9. Exit");
        System.out.println("========================================");
    }

    // =========================================================================
    // 1. EMPLOYEE MANAGEMENT SUBMENU
    // =========================================================================
    private static void handleEmployeeManagement() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----------------------------------------");
            System.out.println("        EMPLOYEE MANAGEMENT MENU        ");
            System.out.println("----------------------------------------");
            System.out.println(" 1. Add New Employee");
            System.out.println(" 2. View All Employees (Roster)");
            System.out.println(" 3. View All Employees (Sorted)");
            System.out.println(" 4. View Detailed Employee Profile");
            System.out.println(" 5. Update Employee Details");
            System.out.println(" 6. Delete Employee Record");
            System.out.println(" 7. Back to Main Menu");
            System.out.println("----------------------------------------");

            int choice = readIntChoice("Select option (1-7): ", 1, 7);
            System.out.println();

            switch (choice) {
                case 1:
                    addNewEmployeeFlow();
                    break;
                case 2:
                    viewAllEmployeesRoster(employeeService.getAllEmployees());
                    break;
                case 3:
                    viewSortedEmployeesFlow();
                    break;
                case 4:
                    viewDetailedProfileFlow();
                    break;
                case 5:
                    updateEmployeeFlow();
                    break;
                case 6:
                    deleteEmployeeFlow();
                    break;
                case 7:
                    back = true;
                    break;
            }
        }
    }

    private static void addNewEmployeeFlow() {
        System.out.println(">>> ADD NEW EMPLOYEE <<<");
        try {
            System.out.print("Select Employee Type (1: Full-Time Salaried, 2: Part-Time Hourly): ");
            int typeChoice = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter Employee ID (e.g., EMP107): ");
            String id = InputValidator.validateEmployeeId(scanner.nextLine().trim());

            System.out.print("Enter Full Name: ");
            String name = InputValidator.validateName(scanner.nextLine().trim());

            System.out.print("Enter Age (18-70): ");
            int age = InputValidator.validateAge(Integer.parseInt(scanner.nextLine().trim()));

            System.out.print("Enter Contact Number (10 digits): ");
            String contact = InputValidator.validatePhone(scanner.nextLine().trim());

            System.out.print("Enter Email Address: ");
            String email = InputValidator.validateEmail(scanner.nextLine().trim());

            System.out.print("Enter Department (Engineering/HR/Finance/Marketing/Operations): ");
            String dept = scanner.nextLine().trim();
            if (dept.isEmpty()) dept = "General";

            System.out.print("Enter Designation: ");
            String desig = scanner.nextLine().trim();
            if (desig.isEmpty()) desig = "Staff";

            System.out.print("Enter Joining Date (YYYY-MM-DD or leave blank for today): ");
            String joinDate = InputValidator.validateDate(scanner.nextLine().trim());

            Employee newEmp;

            if (typeChoice == 1) {
                // Full-Time
                System.out.print("Enter Monthly Basic Salary (INR): ");
                double basic = Double.parseDouble(scanner.nextLine().trim());
                InputValidator.validatePositiveSalary(basic, "Basic Salary");

                System.out.print("Enter Annual Bonus Percentage (e.g., 10 for 10%): ");
                double bonus = Double.parseDouble(scanner.nextLine().trim());
                InputValidator.validateNonNegativeSalary(bonus, "Annual Bonus Percentage");

                System.out.print("Automatically calculate standard allowances & deductions? (Y/N): ");
                String auto = scanner.nextLine().trim().toUpperCase();

                SalaryDetails sd;
                SalaryDeduction dd;
                if (auto.startsWith("Y")) {
                    sd = SalaryDetails.createStandardAllowances(basic);
                    double gross = sd.calculateGrossSalary();
                    dd = SalaryDeduction.createStandardDeductions(basic, gross);
                } else {
                    sd = inputCustomAllowances(basic);
                    double gross = sd.calculateGrossSalary();
                    dd = inputCustomDeductions(basic, gross);
                }

                newEmp = new FullTimeEmployee(id, name, age, contact, email, dept, desig, joinDate, sd, dd, bonus);

            } else {
                // Part-Time
                System.out.print("Enter Hourly Rate (INR): ");
                double hourlyRate = Double.parseDouble(scanner.nextLine().trim());
                InputValidator.validatePositiveSalary(hourlyRate, "Hourly Rate");

                System.out.print("Enter Hours Worked Per Month: ");
                int hours = Integer.parseInt(scanner.nextLine().trim());
                if (hours < 0) throw new InvalidSalaryException("Hours worked cannot be negative.");

                double computedBasic = hourlyRate * hours;
                System.out.printf("Computed Base Wages: INR %.2f\n", computedBasic);

                SalaryDetails sd = new SalaryDetails(0, 0, 0, 1000, 500, 250);
                SalaryDeduction dd = new SalaryDeduction(0, 200, 500, 200);

                newEmp = new PartTimeEmployee(id, name, age, contact, email, dept, desig, joinDate, sd, dd, hourlyRate, hours);
            }

            employeeService.addEmployee(newEmp);
            System.out.printf("\n[Success] Employee '%s' [%s] successfully added and saved to storage!\n",
                    newEmp.getName(), newEmp.getEmployeeId());

        } catch (NumberFormatException e) {
            System.out.println("[Input Error] Invalid numeric value entered: " + e.getMessage());
        } catch (DuplicateEmployeeException | InvalidEmployeeException | InvalidSalaryException | IOException e) {
            System.out.println("[Error] Failed to add employee: " + e.getMessage());
        }
    }

    private static void viewAllEmployeesRoster(List<Employee> list) {
        if (list.isEmpty()) {
            System.out.println("[Notice] No employee records found in system.");
            return;
        }

        System.out.println("\n" + "=".repeat(110));
        System.out.printf("%65s\n", "ACTIVE EMPLOYEE ROSTER (" + list.size() + " EMPLOYEES)");
        System.out.println("=".repeat(110));
        System.out.printf("%-8s | %-18s | %-10s | %-14s | %-16s | %10s | %10s | %10s\n",
                "ID", "Name", "Type", "Department", "Designation", "Basic Pay", "Gross Pay", "Net Pay");
        System.out.println("-".repeat(110));

        for (Employee e : list) {
            System.out.printf("%-8s | %-18s | %-10s | %-14s | %-16s | %10.2f | %10.2f | %10.2f\n",
                    e.getEmployeeId(), e.getName(), e.getEmployeeType(), e.getDepartment(),
                    e.getDesignation(), e.getBasicSalary(), e.calculateGrossSalary(), e.calculateNetSalary());
        }

        System.out.println("=".repeat(110) + "\n");
    }

    private static void viewSortedEmployeesFlow() {
        System.out.println("Sort Employees By:");
        System.out.println(" 1. Employee ID (Natural Comparable order)");
        System.out.println(" 2. Employee Name (Alphabetical)");
        System.out.println(" 3. Basic Salary (Highest first)");
        System.out.println(" 4. Gross Salary (Highest first)");
        System.out.println(" 5. Net Salary (Highest first)");
        System.out.println(" 6. Department, then Name");

        int sortChoice = readIntChoice("Choose sorting strategy (1-6): ", 1, 6);
        Comparator<Employee> comparator;
        switch (sortChoice) {
            case 1: comparator = EmployeeSorter.BY_ID_ASC; break;
            case 2: comparator = EmployeeSorter.BY_NAME_ASC; break;
            case 3: comparator = EmployeeSorter.BY_BASIC_SALARY_DESC; break;
            case 4: comparator = EmployeeSorter.BY_GROSS_SALARY_DESC; break;
            case 5: comparator = EmployeeSorter.BY_NET_SALARY_DESC; break;
            case 6: comparator = EmployeeSorter.BY_DEPARTMENT_THEN_NAME; break;
            default: comparator = EmployeeSorter.BY_ID_ASC;
        }

        List<Employee> sorted = employeeService.getSortedEmployees(comparator);
        viewAllEmployeesRoster(sorted);
    }

    private static void viewDetailedProfileFlow() {
        System.out.print("Enter Employee ID to view profile: ");
        String id = scanner.nextLine().trim();

        Optional<Employee> opt = employeeService.getEmployeeById(id);
        if (opt.isPresent()) {
            Employee emp = opt.get();
            System.out.println("\n" + "=".repeat(60));
            System.out.printf("%35s\n", "EMPLOYEE PROFILE: " + emp.getEmployeeId());
            System.out.println("=".repeat(60));
            System.out.println(emp.getFormattedDetails());
            System.out.println("-".repeat(60));
            System.out.println("Salary Allowances Breakdown:");
            System.out.println("  " + emp.getSalaryDetails());
            System.out.println("Salary Deductions Breakdown:");
            System.out.println("  " + emp.getSalaryDeduction());
            System.out.println("=".repeat(60) + "\n");
        } else {
            System.out.println("[Error] Employee ID '" + id + "' not found.");
        }
    }

    private static void updateEmployeeFlow() {
        System.out.print("Enter Employee ID to update: ");
        String id = scanner.nextLine().trim();

        Optional<Employee> opt = employeeService.getEmployeeById(id);
        if (!opt.isPresent()) {
            System.out.println("[Error] Employee ID '" + id + "' not found.");
            return;
        }

        Employee emp = opt.get();
        System.out.println("[Notice] Updating: " + emp.getName() + " (" + emp.getEmployeeId() + ")");
        System.out.println("Press ENTER to keep existing values intact.");

        try {
            System.out.printf("Name [%s]: ", emp.getName());
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) emp.setName(InputValidator.validateName(name));

            System.out.printf("Age [%d]: ", emp.getAge());
            String ageStr = scanner.nextLine().trim();
            if (!ageStr.isEmpty()) emp.setAge(InputValidator.validateAge(Integer.parseInt(ageStr)));

            System.out.printf("Contact [%s]: ", emp.getContactNumber());
            String contact = scanner.nextLine().trim();
            if (!contact.isEmpty()) emp.setContactNumber(InputValidator.validatePhone(contact));

            System.out.printf("Email [%s]: ", emp.getEmail());
            String email = scanner.nextLine().trim();
            if (!email.isEmpty()) emp.setEmail(InputValidator.validateEmail(email));

            System.out.printf("Department [%s]: ", emp.getDepartment());
            String dept = scanner.nextLine().trim();
            if (!dept.isEmpty()) emp.setDepartment(dept);

            System.out.printf("Designation [%s]: ", emp.getDesignation());
            String desig = scanner.nextLine().trim();
            if (!desig.isEmpty()) emp.setDesignation(desig);

            employeeService.updateEmployee(emp);
            System.out.println("\n[Success] Employee details updated successfully!");

        } catch (Exception e) {
            System.out.println("[Error] Update failed: " + e.getMessage());
        }
    }

    private static void deleteEmployeeFlow() {
        System.out.print("Enter Employee ID to delete: ");
        String id = scanner.nextLine().trim();

        Optional<Employee> opt = employeeService.getEmployeeById(id);
        if (!opt.isPresent()) {
            System.out.println("[Error] Employee ID '" + id + "' not found.");
            return;
        }

        Employee emp = opt.get();
        System.out.printf("Are you sure you want to delete '%s' (%s)? (YES/NO): ", emp.getName(), emp.getEmployeeId());
        String confirm = scanner.nextLine().trim().toUpperCase();

        if ("YES".equals(confirm)) {
            try {
                employeeService.deleteEmployee(id);
                System.out.println("[Success] Employee record permanently deleted.");
            } catch (Exception e) {
                System.out.println("[Error] Deletion failed: " + e.getMessage());
            }
        } else {
            System.out.println("[Cancelled] Deletion aborted by user.");
        }
    }

    // =========================================================================
    // 2. SALARY MANAGEMENT SUBMENU
    // =========================================================================
    private static void handleSalaryManagement() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----------------------------------------");
            System.out.println("          SALARY MANAGEMENT             ");
            System.out.println("----------------------------------------");
            System.out.println(" 1. View Employee Salary Breakdown");
            System.out.println(" 2. Configure / Update Allowances");
            System.out.println(" 3. Configure / Update Deductions");
            System.out.println(" 4. Recompute Standard Allowances & Deductions");
            System.out.println(" 5. Back to Main Menu");
            System.out.println("----------------------------------------");

            int choice = readIntChoice("Select option (1-5): ", 1, 5);
            System.out.println();

            switch (choice) {
                case 1:
                    viewSalaryBreakdownFlow();
                    break;
                case 2:
                    configureAllowancesFlow();
                    break;
                case 3:
                    configureDeductionsFlow();
                    break;
                case 4:
                    recomputeStandardSalaryFlow();
                    break;
                case 5:
                    back = true;
                    break;
            }
        }
    }

    private static void viewSalaryBreakdownFlow() {
        System.out.print("Enter Employee ID: ");
        String id = scanner.nextLine().trim();

        Optional<Employee> opt = employeeService.getEmployeeById(id);
        if (!opt.isPresent()) {
            System.out.println("[Error] Employee ID '" + id + "' not found.");
            return;
        }

        Employee e = opt.get();
        SalaryDetails sd = e.getSalaryDetails();
        SalaryDeduction dd = e.getSalaryDeduction();

        System.out.println("\n" + "=".repeat(70));
        System.out.printf("%45s\n", "SALARY BREAKDOWN: " + e.getName() + " (" + e.getEmployeeId() + ")");
        System.out.println("=".repeat(70));
        System.out.printf(" Employee Type : %s\n", e.getEmployeeType());
        System.out.printf(" Department    : %s | Designation: %s\n", e.getDepartment(), e.getDesignation());
        System.out.println("-".repeat(70));
        System.out.printf(" [EARNINGS / ALLOWANCES]\n");
        System.out.printf("   Basic Salary             : INR %10.2f\n", e.getBasicSalary());
        System.out.printf("   House Rent Allow (HRA)   : INR %10.2f\n", sd.getHra());
        System.out.printf("   Dearness Allow (DA)      : INR %10.2f\n", sd.getDa());
        System.out.printf("   Travel Allow (TA)        : INR %10.2f\n", sd.getTa());
        System.out.printf("   Medical Allowance        : INR %10.2f\n", sd.getMedicalAllowance());
        System.out.printf("   Other Allowances         : INR %10.2f\n", sd.getOtherAllowances());
        System.out.printf("   ---------------------------------------\n");
        System.out.printf("   TOTAL GROSS EARNINGS     : INR %10.2f\n", e.calculateGrossSalary());
        System.out.println("-".repeat(70));
        System.out.printf(" [DEDUCTIONS / TAXES]\n");
        System.out.printf("   Provident Fund (PF)      : INR %10.2f\n", dd.getProvidentFund());
        System.out.printf("   Professional Tax         : INR %10.2f\n", dd.getProfessionalTax());
        System.out.printf("   Income Tax (TDS)         : INR %10.2f\n", dd.getIncomeTax());
        System.out.printf("   Other Deductions         : INR %10.2f\n", dd.getOtherDeductions());
        System.out.printf("   ---------------------------------------\n");
        System.out.printf("   TOTAL DEDUCTIONS         : INR %10.2f\n", dd.getTotalDeductions());
        System.out.println("=".repeat(70));
        System.out.printf(" >>> NET PAYABLE SALARY     : INR %10.2f <<<\n", e.calculateNetSalary());
        System.out.println("=".repeat(70) + "\n");
    }

    private static void configureAllowancesFlow() {
        System.out.print("Enter Employee ID: ");
        String id = scanner.nextLine().trim();

        Optional<Employee> opt = employeeService.getEmployeeById(id);
        if (!opt.isPresent()) {
            System.out.println("[Error] Employee ID '" + id + "' not found.");
            return;
        }

        Employee e = opt.get();
        System.out.println("Configuring allowances for: " + e.getName());
        try {
            System.out.printf("Current Basic Pay: INR %.2f. Enter New Basic Pay: ", e.getBasicSalary());
            double basic = Double.parseDouble(scanner.nextLine().trim());
            SalaryDetails newDetails = inputCustomAllowances(basic);
            employeeService.updateAllowances(e.getEmployeeId(), newDetails);
            System.out.println("\n[Success] Allowances successfully updated and saved!");
        } catch (Exception ex) {
            System.out.println("[Error] Could not update allowances: " + ex.getMessage());
        }
    }

    private static void configureDeductionsFlow() {
        System.out.print("Enter Employee ID: ");
        String id = scanner.nextLine().trim();

        Optional<Employee> opt = employeeService.getEmployeeById(id);
        if (!opt.isPresent()) {
            System.out.println("[Error] Employee ID '" + id + "' not found.");
            return;
        }

        Employee e = opt.get();
        System.out.println("Configuring deductions for: " + e.getName());
        try {
            double basic = e.getBasicSalary();
            double gross = e.calculateGrossSalary();
            SalaryDeduction newDeductions = inputCustomDeductions(basic, gross);
            employeeService.updateDeductions(e.getEmployeeId(), newDeductions);
            System.out.println("\n[Success] Deductions successfully updated and saved!");
        } catch (Exception ex) {
            System.out.println("[Error] Could not update deductions: " + ex.getMessage());
        }
    }

    private static void recomputeStandardSalaryFlow() {
        System.out.print("Enter Employee ID: ");
        String id = scanner.nextLine().trim();

        Optional<Employee> opt = employeeService.getEmployeeById(id);
        if (!opt.isPresent()) {
            System.out.println("[Error] Employee ID '" + id + "' not found.");
            return;
        }

        Employee e = opt.get();
        try {
            double basic = e.getBasicSalary();
            if (basic <= 0) {
                System.out.print("Current basic is zero. Enter new basic salary: ");
                basic = Double.parseDouble(scanner.nextLine().trim());
            }

            SalaryDetails stdSd = SalaryDetails.createStandardAllowances(basic);
            double gross = stdSd.calculateGrossSalary();
            SalaryDeduction stdDd = SalaryDeduction.createStandardDeductions(basic, gross);

            employeeService.updateAllowances(e.getEmployeeId(), stdSd);
            employeeService.updateDeductions(e.getEmployeeId(), stdDd);

            System.out.println("\n[Success] Recomputed standard allowances and statutory deductions!");
            System.out.printf("  New Gross: INR %.2f | New Net: INR %.2f\n",
                    e.calculateGrossSalary(), e.calculateNetSalary());
        } catch (Exception ex) {
            System.out.println("[Error] Failed recomputing: " + ex.getMessage());
        }
    }

    // =========================================================================
    // 3. GENERATE MONTHLY PAYROLL
    // =========================================================================
    private static void handleGenerateMonthlyPayroll() {
        System.out.println("========================================");
        System.out.println("       GENERATE MONTHLY PAYROLL         ");
        System.out.println("========================================");

        try {
            int currentYear = LocalDate.now().getYear();
            int currentMonth = LocalDate.now().getMonthValue();

            System.out.printf("Enter Payroll Month (1-12) [Default %d]: ", currentMonth);
            String mStr = scanner.nextLine().trim();
            int month = mStr.isEmpty() ? currentMonth : Integer.parseInt(mStr);

            System.out.printf("Enter Payroll Year (2000-2100) [Default %d]: ", currentYear);
            String yStr = scanner.nextLine().trim();
            int year = yStr.isEmpty() ? currentYear : Integer.parseInt(yStr);

            System.out.println("\nSelect Processing Execution Mode:");
            System.out.println(" 1. Sequential Mode");
            System.out.println(" 2. Multithreaded Mode (Producer-Consumer Queue, Worker Threads)");
            int modeChoice = readIntChoice("Choose mode (1 or 2): ", 1, 2);
            boolean multithreaded = (modeChoice == 2);

            System.out.printf("\nProcessing payroll for %02d/%04d across %d employees...\n",
                    month, year, employeeService.getEmployeeCount());

            long startTime = System.currentTimeMillis();
            List<PayrollRecord> generated = payrollService.generateMonthlyPayroll(month, year, multithreaded);
            long elapsed = System.currentTimeMillis() - startTime;

            double totalGross = generated.stream().mapToDouble(PayrollRecord::getGrossSalary).sum();
            double totalDeductions = generated.stream().mapToDouble(PayrollRecord::getTotalDeductions).sum();
            double totalNet = generated.stream().mapToDouble(PayrollRecord::getNetSalary).sum();

            System.out.println("\n" + "=".repeat(75));
            System.out.printf("[SUCCESS] Payroll for %02d/%04d successfully generated in %d ms!\n", month, year, elapsed);
            System.out.printf("  Processed Employees   : %d\n", generated.size());
            System.out.printf("  Total Gross Payout    : INR %12.2f\n", totalGross);
            System.out.printf("  Total Statutory Deduct: INR %12.2f\n", totalDeductions);
            System.out.printf("  Total Net Disbursal   : INR %12.2f\n", totalNet);
            System.out.println("  Salary Slips Created  : Saved as .txt files in 'salary_slips/' directory");
            System.out.println("=".repeat(75) + "\n");

        } catch (PayrollAlreadyProcessedException e) {
            System.out.println("\n[Duplicate Prevented] " + e.getMessage());
            System.out.println("Duplicate payroll processing for the same month is disallowed.");
        } catch (InvalidEmployeeException e) {
            System.out.println("\n[Validation Error] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n[Error] Payroll generation failed: " + e.getMessage());
        }
    }

    // =========================================================================
    // 4. VIEW PAYROLL RECORDS SUBMENU
    // =========================================================================
    private static void handleViewPayrollRecords() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----------------------------------------");
            System.out.println("         VIEW PAYROLL RECORDS           ");
            System.out.println("----------------------------------------");
            System.out.println(" 1. View Monthly Payroll Roster");
            System.out.println(" 2. View Departmental Payroll 2D Matrix (Module 2)");
            System.out.println(" 3. Search Payroll Record by Employee & Month");
            System.out.println(" 4. View Lifetime Payroll History of Employee");
            System.out.println(" 5. View Total Monthly Payroll Expenditure");
            System.out.println(" 6. View System Operation Audit Log (LinkedList)");
            System.out.println(" 7. Back to Main Menu");
            System.out.println("----------------------------------------");

            int choice = readIntChoice("Select option (1-7): ", 1, 7);
            System.out.println();

            switch (choice) {
                case 1:
                    viewMonthlyPayrollRosterFlow();
                    break;
                case 2:
                    viewDepartmentalMatrixFlow();
                    break;
                case 3:
                    searchPayrollRecordFlow();
                    break;
                case 4:
                    viewLifetimePayrollHistoryFlow();
                    break;
                case 5:
                    viewMonthlyExpenditureFlow();
                    break;
                case 6:
                    viewAuditLogFlow();
                    break;
                case 7:
                    back = true;
                    break;
            }
        }
    }

    private static void viewMonthlyPayrollRosterFlow() {
        System.out.print("Enter Month (1-12): ");
        int m = readIntChoice("", 1, 12);
        System.out.print("Enter Year (e.g., 2026): ");
        int y = readIntChoice("", 2000, 2100);

        List<PayrollRecord> records = payrollService.getPayrollRecordsForMonth(m, y);
        if (records.isEmpty()) {
            System.out.printf("[Notice] No payroll records found for period %02d/%04d.\n", m, y);
            return;
        }

        System.out.println("\n" + "=".repeat(115));
        System.out.printf("%65s\n", "PAYROLL ROSTER FOR PERIOD " + String.format("%02d/%04d", m, y));
        System.out.println("=".repeat(115));
        System.out.printf("%-18s | %-8s | %-16s | %-12s | %10s | %10s | %10s | %s\n",
                "Record ID", "Emp ID", "Name", "Department", "Gross Pay", "Deductions", "Net Pay", "Pay Date");
        System.out.println("-".repeat(115));

        for (PayrollRecord r : records) {
            System.out.printf("%-18s | %-8s | %-16s | %-12s | %10.2f | %10.2f | %10.2f | %s\n",
                    r.getRecordId(), r.getEmployeeId(), r.getEmployeeName(), r.getDepartment(),
                    r.getGrossSalary(), r.getTotalDeductions(), r.getNetSalary(), r.getPaymentDate());
        }

        double[] totals = payrollService.calculateMonthlyExpenditure(m, y);
        System.out.println("-".repeat(115));
        System.out.printf("%-58s | %10.2f | %10.2f | %10.2f |\n",
                "MONTHLY TOTAL EXPENDITURE (" + records.size() + " EMPLOYEES)", totals[0], totals[1], totals[2]);
        System.out.println("=".repeat(115) + "\n");
    }

    private static void viewDepartmentalMatrixFlow() {
        System.out.print("Enter Month (1-12): ");
        int m = readIntChoice("", 1, 12);
        System.out.print("Enter Year (e.g., 2026): ");
        int y = readIntChoice("", 2000, 2100);

        List<PayrollRecord> records = payrollService.getPayrollRecordsForMonth(m, y);
        if (records.isEmpty()) {
            System.out.printf("[Notice] No payroll records available for %02d/%04d to construct matrix.\n", m, y);
            return;
        }

        // Module 2: Demonstrating 2D Array Matrix Analysis
        MatrixReportUtil.displayDepartmentalMatrix(records);
    }

    private static void searchPayrollRecordFlow() {
        System.out.print("Enter Employee ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Enter Month (1-12): ");
        int m = readIntChoice("", 1, 12);
        System.out.print("Enter Year (2000-2100): ");
        int y = readIntChoice("", 2000, 2100);

        Optional<PayrollRecord> opt = payrollService.searchPayrollRecord(id, m, y);
        if (opt.isPresent()) {
            PayrollRecord rec = opt.get();
            System.out.println("\n[Found Record]");
            System.out.println(rec.toFormattedSalarySlip());
        } else {
            System.out.printf("[Notice] No record found for employee '%s' for period %02d/%04d.\n", id, m, y);
        }
    }

    private static void viewLifetimePayrollHistoryFlow() {
        System.out.print("Enter Employee ID: ");
        String id = scanner.nextLine().trim();

        List<PayrollRecord> history = payrollService.getEmployeePayrollHistory(id);
        if (history.isEmpty()) {
            System.out.println("[Notice] No historical payroll records found for employee: " + id);
            return;
        }

        System.out.println("\n" + "=".repeat(85));
        System.out.printf("%50s\n", "LIFETIME PAYROLL HISTORY: " + id.toUpperCase());
        System.out.println("=".repeat(85));
        System.out.printf("%-18s | %-7s | %10s | %10s | %10s | %s\n",
                "Record ID", "Period", "Gross Pay", "Deductions", "Net Pay", "Payment Date");
        System.out.println("-".repeat(85));

        for (PayrollRecord r : history) {
            System.out.printf("%-18s | %02d/%04d | %10.2f | %10.2f | %10.2f | %s\n",
                    r.getRecordId(), r.getMonth(), r.getYear(),
                    r.getGrossSalary(), r.getTotalDeductions(), r.getNetSalary(), r.getPaymentDate());
        }
        System.out.println("=".repeat(85) + "\n");
    }

    private static void viewMonthlyExpenditureFlow() {
        System.out.print("Enter Month (1-12): ");
        int m = readIntChoice("", 1, 12);
        System.out.print("Enter Year (2000-2100): ");
        int y = readIntChoice("", 2000, 2100);

        double[] totals = payrollService.calculateMonthlyExpenditure(m, y);
        List<PayrollRecord> recs = payrollService.getPayrollRecordsForMonth(m, y);

        System.out.println("\n" + "=".repeat(60));
        System.out.printf("%40s\n", "MONTHLY EXPENDITURE: " + String.format("%02d/%04d", m, y));
        System.out.println("=".repeat(60));
        System.out.printf(" Total Employees Processed : %d\n", recs.size());
        System.out.printf(" Total Gross Expenditure   : INR %12.2f\n", totals[0]);
        System.out.printf(" Total Statutory Deductions: INR %12.2f\n", totals[1]);
        System.out.printf(" Total Net Company Payout  : INR %12.2f\n", totals[2]);
        System.out.println("=".repeat(60) + "\n");
    }

    private static void viewAuditLogFlow() {
        List<String> auditList = payrollService.getAuditHistory();
        System.out.println("\n" + "=".repeat(75));
        System.out.println("               SYSTEM OPERATION AUDIT TRAIL (LINKEDLIST)");
        System.out.println("=".repeat(75));
        int idx = 1;
        for (String entry : auditList) {
            System.out.printf("[%02d] %s\n", idx++, entry);
        }
        System.out.println("=".repeat(75) + "\n");
    }

    // =========================================================================
    // 5. GENERATE SALARY SLIP SUBMENU
    // =========================================================================
    private static void handleGenerateSalarySlip() {
        System.out.println("----------------------------------------");
        System.out.println("         SALARY SLIP GENERATOR          ");
        System.out.println("----------------------------------------");
        System.out.println(" 1. View & Regenerate Single Salary Slip (.txt)");
        System.out.println(" 2. Regenerate All Slips for a Month");
        System.out.println(" 3. Back to Main Menu");
        System.out.println("----------------------------------------");

        int choice = readIntChoice("Select option (1-3): ", 1, 3);
        System.out.println();

        if (choice == 1) {
            System.out.print("Enter Employee ID: ");
            String empId = scanner.nextLine().trim();
            System.out.print("Enter Month (1-12): ");
            int m = readIntChoice("", 1, 12);
            System.out.print("Enter Year (2000-2100): ");
            int y = readIntChoice("", 2000, 2100);

            Optional<PayrollRecord> opt = payrollService.searchPayrollRecord(empId, m, y);
            if (opt.isPresent()) {
                PayrollRecord rec = opt.get();
                // Display in console
                System.out.println(rec.toFormattedSalarySlip());
                // Write/Regenerate file
                try {
                    File slipFile = payrollService.regenerateSalarySlip(rec.getRecordId());
                    System.out.println("[Success] Salary slip file written to: " + slipFile.getAbsolutePath());
                } catch (IOException e) {
                    System.out.println("[Error] Could not save slip file: " + e.getMessage());
                }
            } else {
                System.out.println("[Notice] No record found for that employee and period. Please generate payroll first.");
            }
        } else if (choice == 2) {
            System.out.print("Enter Month (1-12): ");
            int m = readIntChoice("", 1, 12);
            System.out.print("Enter Year (2000-2100): ");
            int y = readIntChoice("", 2000, 2100);

            List<PayrollRecord> records = payrollService.getPayrollRecordsForMonth(m, y);
            if (records.isEmpty()) {
                System.out.println("[Notice] No payroll records found for that month.");
                return;
            }

            int count = 0;
            for (PayrollRecord rec : records) {
                try {
                    payrollService.regenerateSalarySlip(rec.getRecordId());
                    count++;
                } catch (IOException e) {
                    System.err.println("Failed generating slip for " + rec.getEmployeeId());
                }
            }
            System.out.printf("[Success] Successfully regenerated %d salary slips in 'salary_slips/' folder.\n", count);
        }
    }

    // =========================================================================
    // 6. SEARCH EMPLOYEE
    // =========================================================================
    private static void handleSearchEmployee() {
        System.out.print("Enter Employee ID or Name to search: ");
        String query = scanner.nextLine().trim();

        List<Employee> matches = employeeService.searchEmployees(query);
        if (matches.isEmpty()) {
            System.out.println("[Notice] No employees matched search query: '" + query + "'");
        } else {
            System.out.printf("[Results] Found %d matching employee(s):\n", matches.size());
            viewAllEmployeesRoster(matches);
        }
    }

    // =========================================================================
    // 7. EMPLOYEE SALARY REPORTS (STREAM API & LAMBDA)
    // =========================================================================
    private static void handleEmployeeSalaryReports() {
        boolean back = false;
        while (!back) {
            System.out.println("\n-------------------------------------------------");
            System.out.println("    EMPLOYEE SALARY REPORTS (STREAM & LAMBDA API)");
            System.out.println("-------------------------------------------------");
            System.out.println(" 1. Top 5 Highest-Paid Employees (limit, sorted)");
            System.out.println(" 2. Filter Employees Earning Above Threshold (filter)");
            System.out.println(" 3. Filter Employees by Department (filter)");
            System.out.println(" 4. Department-wise Salary Analytics (groupingBy)");
            System.out.println(" 5. Mid-Tier Salary Bracket (skip & limit)");
            System.out.println(" 6. Distinct Designations (distinct, map)");
            System.out.println(" 7. Salary Spectrum Extremes (max, min)");
            System.out.println(" 8. Back to Main Menu");
            System.out.println("-------------------------------------------------");

            int choice = readIntChoice("Select option (1-8): ", 1, 8);
            System.out.println();

            switch (choice) {
                case 1:
                    reportService.displayTopHighestPaidEmployees(5);
                    break;
                case 2:
                    System.out.print("Enter Minimum Net Salary Threshold (INR): ");
                    double threshold = Double.parseDouble(scanner.nextLine().trim());
                    reportService.displayEmployeesEarningAbove(threshold);
                    break;
                case 3:
                    System.out.println("Available Departments: " + employeeService.getAllDepartments());
                    System.out.print("Enter Department Name: ");
                    String dept = scanner.nextLine().trim();
                    reportService.displayEmployeesByDepartment(dept);
                    break;
                case 4:
                    reportService.displayDepartmentWiseSummary();
                    break;
                case 5:
                    reportService.displayMidTierEmployees(2, 3);
                    break;
                case 6:
                    reportService.displayDistinctDesignations();
                    break;
                case 7:
                    reportService.displayOutlierEarners();
                    break;
                case 8:
                    back = true;
                    break;
            }
        }
    }

    // =========================================================================
    // 8. IMPORT/EXPORT CSV & BACKUPS
    // =========================================================================
    private static void handleImportExportAndBackups() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----------------------------------------");
            System.out.println("       IMPORT / EXPORT & BACKUPS        ");
            System.out.println("----------------------------------------");
            System.out.println(" 1. Export Employee Records to CSV");
            System.out.println(" 2. Import Employee Records from CSV");
            System.out.println(" 3. Export Monthly Payroll to CSV");
            System.out.println(" 4. Create Binary Backup (.dat Byte Stream)");
            System.out.println(" 5. Restore from Binary Backup (.dat Byte Stream)");
            System.out.println(" 6. Back to Main Menu");
            System.out.println("----------------------------------------");

            int choice = readIntChoice("Select option (1-6): ", 1, 6);
            System.out.println();

            switch (choice) {
                case 1:
                    exportEmployeesCsvFlow();
                    break;
                case 2:
                    importEmployeesCsvFlow();
                    break;
                case 3:
                    exportMonthlyPayrollCsvFlow();
                    break;
                case 4:
                    createBinaryBackupFlow();
                    break;
                case 5:
                    restoreBinaryBackupFlow();
                    break;
                case 6:
                    back = true;
                    break;
            }
        }
    }

    private static void exportEmployeesCsvFlow() {
        File dest = new File("exports" + File.separator + "employees_export.csv");
        try {
            employeeService.exportToCsv(dest);
            System.out.println("[Success] Employee roster exported to: " + dest.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("[Error] CSV export failed: " + e.getMessage());
        }
    }

    private static void importEmployeesCsvFlow() {
        System.out.print("Enter full or relative path to CSV file to import: ");
        String path = scanner.nextLine().trim();
        File src = new File(path);

        try {
            int count = employeeService.importFromCsv(src);
            System.out.printf("[Success] Imported and merged %d new employee records from '%s'!\n", count, src.getName());
        } catch (Exception e) {
            System.out.println("[Error] Import failed: " + e.getMessage());
        }
    }

    private static void exportMonthlyPayrollCsvFlow() {
        System.out.print("Enter Month (1-12): ");
        int m = readIntChoice("", 1, 12);
        System.out.print("Enter Year (2000-2100): ");
        int y = readIntChoice("", 2000, 2100);

        String fileName = String.format("payroll_export_%02d_%04d.csv", m, y);
        File dest = new File("exports" + File.separator + fileName);

        try {
            payrollService.exportMonthlyPayrollToCsv(m, y, dest);
            System.out.println("[Success] Monthly payroll records exported to: " + dest.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("[Error] Export failed: " + e.getMessage());
        }
    }

    private static void createBinaryBackupFlow() {
        File backupFile = new File("data" + File.separator + "payroll_backup.dat");
        try {
            payrollService.createBackup(backupFile);
            System.out.println("[Success] Full binary snapshot backup created using Byte Streams!");
            System.out.println("  Saved to: " + backupFile.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("[Error] Backup creation failed: " + e.getMessage());
        }
    }

    private static void restoreBinaryBackupFlow() {
        File backupFile = new File("data" + File.separator + "payroll_backup.dat");
        if (!backupFile.exists()) {
            System.out.println("[Notice] No binary backup found at: " + backupFile.getAbsolutePath());
            return;
        }

        System.out.print("Restoring will overwrite currently loaded memory state. Proceed? (YES/NO): ");
        String confirm = scanner.nextLine().trim().toUpperCase();
        if ("YES".equals(confirm)) {
            try {
                payrollService.restoreBackup(backupFile);
                System.out.println("[Success] Successfully restored state from binary backup file!");
            } catch (Exception e) {
                System.out.println("[Error] Restoration failed: " + e.getMessage());
            }
        } else {
            System.out.println("[Cancelled] Restoration aborted.");
        }
    }

    private static void exitApplication() {
        System.out.println("================================================================================");
        System.out.println("              THANK YOU FOR USING APEX PAYROLL MANAGEMENT SYSTEM                ");
        System.out.println("                   All data synced safely to permanent storage.                 ");
        System.out.println("================================================================================");
    }

    // =========================================================================
    // HELPER METHODS FOR INPUT & VALIDATION
    // =========================================================================
    private static int readIntChoice(String prompt, int min, int max) {
        while (true) {
            if (!prompt.isEmpty()) {
                System.out.print(prompt);
            }
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf("Please enter a valid number between %d and %d: ", min, max);
            } catch (NumberFormatException e) {
                System.out.printf("Invalid numeric input. Enter a number between %d and %d: ", min, max);
            }
        }
    }

    private static SalaryDetails inputCustomAllowances(double basic) throws InvalidSalaryException {
        System.out.println("--- Enter Allowance Components (INR) ---");
        System.out.print("House Rent Allowance (HRA): ");
        double hra = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Dearness Allowance (DA): ");
        double da = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Travel Allowance (TA): ");
        double ta = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Medical Allowance: ");
        double med = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Other Allowances: ");
        double other = Double.parseDouble(scanner.nextLine().trim());

        return SalaryDetails.createValidated(basic, hra, da, ta, med, other);
    }

    private static SalaryDeduction inputCustomDeductions(double basic, double gross) throws InvalidSalaryException {
        System.out.println("--- Enter Deduction Components (INR) ---");
        System.out.print("Provident Fund (PF): ");
        double pf = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Professional Tax: ");
        double pt = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Income Tax (TDS): ");
        double it = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Other Deductions: ");
        double other = Double.parseDouble(scanner.nextLine().trim());

        return SalaryDeduction.createValidated(pf, pt, it, other);
    }
}
