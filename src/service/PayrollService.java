package service;

import exceptions.InvalidEmployeeException;
import exceptions.PayrollAlreadyProcessedException;
import model.Employee;
import model.PayrollRecord;
import storage.FileDataManager;
import threads.PayrollProcessingThread;
import threads.PayrollQueue;
import threads.PayrollTask;
import utils.InputValidator;
import utils.SalarySlipGenerator;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Service managing monthly enterprise payroll generation, duplicate prevention,
 * multithreaded processing, history searching, and salary slip generation.
 * Demonstrates:
 * - Module 4: LinkedHashMap, TreeMap, LinkedList, Queue
 * - Module 5: Multithreading, Thread lifecycle, Synchronized, wait/notify
 * - Module 8: Text file generation & Byte stream backup
 */
public class PayrollService {

    // Module 4: Ordered records using LinkedHashMap
    private final Map<String, PayrollRecord> allPayrollRecordsMap;

    // Module 4: Chronologically sorted monthly history using TreeMap ("YYYY-MM" -> List<PayrollRecord>)
    private final TreeMap<String, List<PayrollRecord>> monthlyPayrollHistoryMap;

    // Module 4: Audit trail operation history using LinkedList
    private final LinkedList<String> operationAuditHistory;

    private final EmployeeService employeeService;
    private final FileDataManager fileDataManager;

    public PayrollService(EmployeeService employeeService, FileDataManager fileDataManager) {
        this.employeeService = employeeService;
        this.fileDataManager = fileDataManager;
        this.allPayrollRecordsMap = new LinkedHashMap<>();
        this.monthlyPayrollHistoryMap = new TreeMap<>();
        this.operationAuditHistory = new LinkedList<>();

        loadAndInitialize();
    }

    private void loadAndInitialize() {
        List<PayrollRecord> records = fileDataManager.loadPayrollRecords();
        allPayrollRecordsMap.clear();
        monthlyPayrollHistoryMap.clear();

        for (PayrollRecord rec : records) {
            allPayrollRecordsMap.put(rec.getRecordId(), rec);
            String key = rec.getMonthYearKey();
            monthlyPayrollHistoryMap.computeIfAbsent(key, k -> new ArrayList<>()).add(rec);
        }

        operationAuditHistory.add("System initialized. Loaded " + records.size() + " payroll records from storage.");
    }

    /**
     * Checks if payroll for a specific employee in a given month and year has already been processed.
     */
    public boolean isPayrollProcessed(String employeeId, int month, int year) {
        String recordId = String.format("PAY_%04d%02d_%s", year, month, employeeId.trim().toUpperCase());
        return allPayrollRecordsMap.containsKey(recordId);
    }

    /**
     * Generates payroll for all current employees for a target month and year.
     * Offers choice of single-threaded or multithreaded execution.
     * Prevents duplicate processing.
     * Transactional: If errors occur, rollback occurs.
     *
     * @param month              target month (1-12)
     * @param year               target year (e.g., 2026)
     * @param useMultithreading  whether to execute using worker threads
     * @return list of newly generated payroll records
     */
    public synchronized List<PayrollRecord> generateMonthlyPayroll(int month, int year, boolean useMultithreading)
            throws InvalidEmployeeException, PayrollAlreadyProcessedException, IOException {

        InputValidator.validateMonth(month);
        InputValidator.validateYear(year);

        List<Employee> activeEmployees = employeeService.getAllEmployees();
        if (activeEmployees.isEmpty()) {
            throw new InvalidEmployeeException("Cannot generate payroll: No employees found in the system.");
        }

        // 1. Duplicate check: Ensure no employee has already been processed for this month/year
        List<String> alreadyProcessed = new ArrayList<>();
        for (Employee emp : activeEmployees) {
            if (isPayrollProcessed(emp.getEmployeeId(), month, year)) {
                alreadyProcessed.add(emp.getEmployeeId());
            }
        }

        if (!alreadyProcessed.isEmpty()) {
            throw new PayrollAlreadyProcessedException(
                    String.format("Payroll for %02d/%04d has already been processed for %d employee(s): %s",
                            month, year, alreadyProcessed.size(), alreadyProcessed));
        }

        List<PayrollRecord> newlyGenerated = new ArrayList<>();

        if (useMultithreading) {
            // ==========================================
            // MULTITHREADED EXECUTION (MODULE 5)
            // ==========================================
            System.out.println("\n[Multithreading] Initializing Producer-Consumer Payroll Engine...");
            PayrollQueue queue = new PayrollQueue(10);
            List<PayrollRecord> sharedResultList = new ArrayList<>();
            Object lockObject = new Object();

            // Create worker threads
            int numWorkers = Math.min(3, Math.max(2, Runtime.getRuntime().availableProcessors()));
            Thread[] workerThreads = new Thread[numWorkers];
            PayrollProcessingThread[] runnables = new PayrollProcessingThread[numWorkers];

            for (int i = 0; i < numWorkers; i++) {
                String workerName = "PayrollWorker-" + (i + 1);
                runnables[i] = new PayrollProcessingThread(workerName, queue, sharedResultList, lockObject);
                workerThreads[i] = new Thread(runnables[i], workerName);
                System.out.printf("[Multithreading] Created %s. Thread State: %s\n",
                        workerName, workerThreads[i].getState());
                workerThreads[i].start(); // Start thread (State becomes RUNNABLE)
            }

            // Producer: feed tasks into the blocking queue
            try {
                for (Employee emp : activeEmployees) {
                    PayrollTask task = new PayrollTask(emp, month, year);
                    queue.produce(task);
                }
                // Signal completion to workers
                queue.markFinished();

                // Wait for all worker threads to complete (join)
                for (Thread t : workerThreads) {
                    t.join();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Multithreaded payroll generation was interrupted: " + e.getMessage());
            }

            newlyGenerated.addAll(sharedResultList);

        } else {
            // ==========================================
            // SEQUENTIAL EXECUTION
            // ==========================================
            System.out.println("\n[Sequential] Processing payroll sequentially...");
            for (Employee emp : activeEmployees) {
                PayrollRecord rec = PayrollRecord.createFromEmployee(emp, month, year);
                newlyGenerated.add(rec);
            }
        }

        // Commit newly generated records into primary collections and disk (Transaction commit)
        String monthKey = String.format("%04d-%02d", year, month);
        List<PayrollRecord> committedRecords = new ArrayList<>(allPayrollRecordsMap.values());
        committedRecords.addAll(newlyGenerated);
        // Write the complete replacement before exposing the new period in memory.
        fileDataManager.savePayrollRecords(committedRecords);

        for (PayrollRecord rec : newlyGenerated) {
            allPayrollRecordsMap.put(rec.getRecordId(), rec);
            monthlyPayrollHistoryMap.computeIfAbsent(monthKey, k -> new ArrayList<>()).add(rec);

            // Automatically generate text salary slip for each employee
            try {
                SalarySlipGenerator.generateSalarySlipFile(rec);
            } catch (IOException e) {
                System.err.println("[Warning] Could not write salary slip file for " + rec.getEmployeeId() + ": " + e.getMessage());
            }
        }

        // Log audit operation (LinkedList)
        String auditMsg = String.format("Generated payroll for period %02d/%04d: %d records processed. Total Net: INR %.2f",
                month, year, newlyGenerated.size(),
                newlyGenerated.stream().mapToDouble(PayrollRecord::getNetSalary).sum());
        operationAuditHistory.add(auditMsg);

        return newlyGenerated;
    }

    /**
     * Retrieves all payroll records for a specific month and year from TreeMap.
     */
    public List<PayrollRecord> getPayrollRecordsForMonth(int month, int year) {
        String key = String.format("%04d-%02d", year, month);
        List<PayrollRecord> list = monthlyPayrollHistoryMap.get(key);
        return (list != null) ? Collections.unmodifiableList(list) : Collections.emptyList();
    }

    /**
     * Searches payroll history for an employee in a specific month and year.
     */
    public Optional<PayrollRecord> searchPayrollRecord(String employeeId, int month, int year) {
        String recordId = String.format("PAY_%04d%02d_%s", year, month, employeeId.trim().toUpperCase());
        return Optional.ofNullable(allPayrollRecordsMap.get(recordId));
    }

    /**
     * Searches all payroll records for a specific employee across all time.
     */
    public List<PayrollRecord> getEmployeePayrollHistory(String employeeId) {
        String targetId = employeeId.trim().toUpperCase();
        List<PayrollRecord> results = new ArrayList<>();
        for (PayrollRecord rec : allPayrollRecordsMap.values()) {
            if (rec.getEmployeeId().equalsIgnoreCase(targetId)) {
                results.add(rec);
            }
        }
        return results;
    }

    /**
     * Calculates total gross, deductions, and net payroll expenditure for a given month.
     */
    public double[] calculateMonthlyExpenditure(int month, int year) {
        List<PayrollRecord> records = getPayrollRecordsForMonth(month, year);
        double totalGross = 0.0;
        double totalDeductions = 0.0;
        double totalNet = 0.0;

        for (PayrollRecord r : records) {
            totalGross += r.getGrossSalary();
            totalDeductions += r.getTotalDeductions();
            totalNet += r.getNetSalary();
        }

        return new double[]{totalGross, totalDeductions, totalNet};
    }

    /**
     * Regenerates a formatted .txt salary slip file for a given record.
     */
    public File regenerateSalarySlip(String recordId) throws IOException {
        PayrollRecord rec = allPayrollRecordsMap.get(recordId);
        if (rec == null) {
            throw new IllegalArgumentException("Payroll record not found with ID: " + recordId);
        }
        return SalarySlipGenerator.generateSalarySlipFile(rec);
    }

    /**
     * Exports monthly payroll records to an external CSV file.
     */
    public void exportMonthlyPayrollToCsv(int month, int year, File destination) throws IOException {
        List<PayrollRecord> records = getPayrollRecordsForMonth(month, year);
        if (records.isEmpty()) {
            throw new IOException("No payroll records found for " + String.format("%02d/%04d", month, year) + " to export.");
        }
        fileDataManager.exportMonthlyPayrollToCsv(records, destination);
    }

    /**
     * Creates a binary snapshot backup file of all data.
     */
    public void createBackup(File target) throws IOException {
        fileDataManager.createBinaryBackup(
                employeeService.getAllEmployees(),
                new ArrayList<>(allPayrollRecordsMap.values()),
                target
        );
        operationAuditHistory.add("Created binary backup at: " + target.getName());
    }

    /**
     * Restores data from a binary snapshot backup file.
     */
    @SuppressWarnings("unchecked")
    public void restoreBackup(File backupFile) throws IOException, ClassNotFoundException {
        Map<String, Object> data = fileDataManager.restoreBinaryBackup(backupFile);
        List<Employee> emps = (List<Employee>) data.get("employees");
        List<PayrollRecord> recs = (List<PayrollRecord>) data.get("records");

        // Clear and rebuild
        allPayrollRecordsMap.clear();
        monthlyPayrollHistoryMap.clear();

        for (PayrollRecord rec : recs) {
            allPayrollRecordsMap.put(rec.getRecordId(), rec);
            String key = rec.getMonthYearKey();
            monthlyPayrollHistoryMap.computeIfAbsent(key, k -> new ArrayList<>()).add(rec);
        }

        fileDataManager.savePayrollRecords(recs);
        fileDataManager.saveEmployees(emps);

        operationAuditHistory.add("Restored binary backup from: " + backupFile.getName());
    }

    /**
     * Returns an unmodifiable list of all payroll records.
     */
    public List<PayrollRecord> getAllPayrollRecords() {
        return Collections.unmodifiableList(new ArrayList<>(allPayrollRecordsMap.values()));
    }

    /**
     * Returns the TreeMap of all monthly records.
     */
    public TreeMap<String, List<PayrollRecord>> getMonthlyPayrollHistoryMap() {
        return monthlyPayrollHistoryMap;
    }

    /**
     * Returns audit history list (LinkedList).
     */
    public List<String> getAuditHistory() {
        return Collections.unmodifiableList(operationAuditHistory);
    }
}
