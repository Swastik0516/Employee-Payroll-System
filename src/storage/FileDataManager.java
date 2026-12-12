package storage;

import exceptions.InvalidEmployeeException;
import exceptions.InvalidSalaryException;
import model.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;

/**
 * Handles persistent file-based data storage and retrieval.
 * Demonstrates:
 * - Module 8: Character Streams (FileReader, FileWriter, BufferedReader, BufferedWriter)
 * - Module 8: Byte Streams (FileInputStream, FileOutputStream, ObjectInputStream, ObjectOutputStream)
 * - Module 8: Try-with-resources, Multi-catch exception handling
 * - Module 8: CSV Import/Export and Binary Snapshot Backups
 */
public class FileDataManager {

    private final File dataDirectory;
    private final File employeesFile;
    private final File payrollFile;

    public FileDataManager() {
        this(new File("data"));
    }

    /** Allows isolated storage locations for tests and alternate deployments. */
    public FileDataManager(File dataDirectory) {
        this.dataDirectory = dataDirectory;
        this.employeesFile = new File(dataDirectory, "employees.csv");
        this.payrollFile = new File(dataDirectory, "payroll_records.csv");
        ensureDataDirectoryExists();
    }

    private void ensureDataDirectoryExists() {
        File dir = dataDirectory;
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void replaceFile(File temporaryFile, File destination) throws IOException {
        try {
            Files.move(temporaryFile.toPath(), destination.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicMoveUnavailable) {
            Files.move(temporaryFile.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // ==========================================
    // EMPLOYEE PERSISTENCE (CHARACTER STREAMS)
    // ==========================================

    /**
     * Saves all employees to data/employees.csv using BufferedWriter and FileWriter.
     */
    public synchronized void saveEmployees(Collection<Employee> employees) throws IOException {
        ensureDataDirectoryExists();
        File file = employeesFile;

        File tempFile = new File(dataDirectory, "employees.csv.tmp");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile, false))) {
            // Write CSV Header
            writer.write("#TYPE,ID,Name,Age,Contact,Email,Department,Designation,JoiningDate,ExtraField,Basic,HRA,DA,TA,Med,Other,PF,PT,IT,OtherDed");
            writer.newLine();

            for (Employee emp : employees) {
                writer.write(emp.toCsv());
                writer.newLine();
            }
            writer.flush();
        }
        replaceFile(tempFile, file);
    }

    /**
     * Loads employees from data/employees.csv using BufferedReader and FileReader.
     * If the file does not exist, creates sample data.
     */
    public List<Employee> loadEmployees() {
        ensureDataDirectoryExists();
        File file = employeesFile;
        List<Employee> loaded = new ArrayList<>();

        if (!file.exists() || file.length() == 0) {
            // Initialize with sample records for academic viva demonstration
            List<Employee> defaults = createSampleEmployees();
            try {
                saveEmployees(defaults);
            } catch (IOException e) {
                System.err.println("[Warning] Failed to initialize default employees file: " + e.getMessage());
            }
            return defaults;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue; // Skip comments and empty lines
                }

                String[] tokens = line.split(",");
                if (tokens.length >= 20) {
                    String type = tokens[0].trim().toUpperCase();
                    try {
                        if ("FULL_TIME".equals(type)) {
                            loaded.add(FullTimeEmployee.fromCsvTokens(tokens));
                        } else if ("PART_TIME".equals(type)) {
                            loaded.add(PartTimeEmployee.fromCsvTokens(tokens));
                        }
                    } catch (InvalidEmployeeException | InvalidSalaryException e) {
                        System.err.println("[Warning] Skipping corrupt employee record line: " + line + " | Cause: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[Error] IOException loading employees: " + e.getMessage());
        }

        return loaded;
    }

    // ==========================================
    // PAYROLL RECORDS PERSISTENCE (CHARACTER STREAMS)
    // ==========================================

    /**
     * Saves all payroll records to data/payroll_records.csv using BufferedWriter.
     */
    public synchronized void savePayrollRecords(Collection<PayrollRecord> records) throws IOException {
        ensureDataDirectoryExists();
        File file = payrollFile;

        File tempFile = new File(dataDirectory, "payroll_records.csv.tmp");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile, false))) {
            writer.write("#RecordID,EmpID,Name,Department,Designation,Month,Year,Basic,HRA,DA,TA,Medical,OtherAll,Gross,PF,PT,IT,OtherDed,TotalDed,Net,PayDate,Status");
            writer.newLine();

            for (PayrollRecord rec : records) {
                writer.write(rec.toCsv());
                writer.newLine();
            }
            writer.flush();
        }
        replaceFile(tempFile, file);
    }

    /**
     * Loads all payroll records from data/payroll_records.csv.
     */
    public List<PayrollRecord> loadPayrollRecords() {
        ensureDataDirectoryExists();
        File file = payrollFile;
        List<PayrollRecord> records = new ArrayList<>();

        if (!file.exists()) {
            return records;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] tokens = line.split(",");
                if (tokens.length >= 22) {
                    try {
                        records.add(PayrollRecord.fromCsvTokens(tokens));
                    } catch (Exception e) {
                        System.err.println("[Warning] Skipping corrupt payroll record: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[Error] IOException loading payroll records: " + e.getMessage());
        }

        return records;
    }

    // ==========================================
    // CSV EXPORT AND IMPORT UTILITIES
    // ==========================================

    /**
     * Exports employees to a user-specified CSV destination file.
     */
    public void exportEmployeesToCsv(Collection<Employee> employees, File destination) throws IOException {
        if (destination.getParentFile() != null && !destination.getParentFile().exists()) {
            destination.getParentFile().mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(destination))) {
            writer.write("#TYPE,ID,Name,Age,Contact,Email,Department,Designation,JoiningDate,ExtraField,Basic,HRA,DA,TA,Med,Other,PF,PT,IT,OtherDed");
            writer.newLine();
            for (Employee emp : employees) {
                writer.write(emp.toCsv());
                writer.newLine();
            }
            writer.flush();
        }
    }

    /**
     * Imports employees from a user-specified CSV file.
     */
    public List<Employee> importEmployeesFromCsv(File sourceFile) throws IOException, InvalidEmployeeException {
        if (!sourceFile.exists()) {
            throw new FileNotFoundException("Source CSV file not found: " + sourceFile.getAbsolutePath());
        }

        List<Employee> imported = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(sourceFile))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] tokens = line.split(",");
                if (tokens.length < 20) {
                    throw new InvalidEmployeeException("Line " + lineNumber + " contains insufficient columns (" + tokens.length + ")");
                }
                String type = tokens[0].trim().toUpperCase();
                try {
                    if ("FULL_TIME".equals(type)) {
                        imported.add(FullTimeEmployee.fromCsvTokens(tokens));
                    } else if ("PART_TIME".equals(type)) {
                        imported.add(PartTimeEmployee.fromCsvTokens(tokens));
                    } else {
                        throw new InvalidEmployeeException("Unknown employee type on line " + lineNumber + ": " + type);
                    }
                } catch (InvalidSalaryException e) {
                    throw new InvalidEmployeeException("Salary error on line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        return imported;
    }

    /**
     * Exports monthly payroll records to an external CSV file.
     */
    public void exportMonthlyPayrollToCsv(List<PayrollRecord> records, File destination) throws IOException {
        if (destination.getParentFile() != null && !destination.getParentFile().exists()) {
            destination.getParentFile().mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(destination))) {
            writer.write("#RecordID,EmpID,Name,Department,Designation,Month,Year,Basic,HRA,DA,TA,Medical,OtherAll,Gross,PF,PT,IT,OtherDed,TotalDed,Net,PayDate,Status");
            writer.newLine();
            for (PayrollRecord rec : records) {
                writer.write(rec.toCsv());
                writer.newLine();
            }
            writer.flush();
        }
    }

    // ==========================================
    // BYTE STREAM BACKUP & RESTORE
    // Demonstrates: FileInputStream, FileOutputStream,
    // ObjectInputStream, ObjectOutputStream
    // ==========================================

    /**
     * Creates a binary serialized snapshot of payroll and employee data.
     * Demonstrates Byte Streams (FileOutputStream, BufferedOutputStream, ObjectOutputStream).
     */
    public synchronized void createBinaryBackup(List<Employee> employees, List<PayrollRecord> records, File targetFile)
            throws IOException {
        if (targetFile.getParentFile() != null && !targetFile.getParentFile().exists()) {
            targetFile.getParentFile().mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(targetFile);
             BufferedOutputStream bos = new BufferedOutputStream(fos);
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {

            // Write metadata and serialized object graphs
            oos.writeUTF("APEX_PAYROLL_BACKUP_V1");
            oos.writeLong(System.currentTimeMillis());
            oos.writeObject(new ArrayList<>(employees));
            oos.writeObject(new ArrayList<>(records));
            oos.flush();
        }
    }

    /**
     * Restores data from a binary serialized backup file.
     * Demonstrates Byte Streams (FileInputStream, BufferedInputStream, ObjectInputStream).
     */
    @SuppressWarnings("unchecked")
    public synchronized Map<String, Object> restoreBinaryBackup(File backupFile)
            throws IOException, ClassNotFoundException {
        if (!backupFile.exists()) {
            throw new FileNotFoundException("Backup file does not exist: " + backupFile.getAbsolutePath());
        }

        Map<String, Object> resultMap = new HashMap<>();

        try (FileInputStream fis = new FileInputStream(backupFile);
             BufferedInputStream bis = new BufferedInputStream(fis);
             ObjectInputStream ois = new ObjectInputStream(bis)) {

            String header = ois.readUTF();
            if (!header.startsWith("APEX_PAYROLL_BACKUP")) {
                throw new IOException("Invalid binary backup header: " + header);
            }
            long timestamp = ois.readLong();
            List<Employee> employees = (List<Employee>) ois.readObject();
            List<PayrollRecord> records = (List<PayrollRecord>) ois.readObject();

            resultMap.put("timestamp", timestamp);
            resultMap.put("employees", employees);
            resultMap.put("records", records);
        }

        return resultMap;
    }

    // ==========================================
    // INITIAL SAMPLE DATA FOR VIVA DEMO
    // ==========================================
    private List<Employee> createSampleEmployees() {
        List<Employee> samples = new ArrayList<>();
        try {
            // 1. Rajesh Sharma - Full Time Senior Engineer
            SalaryDetails sd1 = SalaryDetails.createValidated(75000, 30000, 15000, 3750, 1500, 1000);
            SalaryDeduction dd1 = SalaryDeduction.createValidated(9000, 200, 7500, 500);
            samples.add(new FullTimeEmployee("EMP101", "Rajesh Sharma", 32, "9876543210",
                    "rajesh.sharma@apex.com", "Engineering", "Lead Architect", "2022-03-15", sd1, dd1, 12.0));

            // 2. Priya Nair - Full Time HR
            SalaryDetails sd2 = SalaryDetails.createValidated(48000, 19200, 9600, 2400, 1500, 1000);
            SalaryDeduction dd2 = SalaryDeduction.createValidated(5760, 200, 2800, 500);
            samples.add(new FullTimeEmployee("EMP102", "Priya Nair", 28, "9812345678",
                    "priya.nair@apex.com", "Human Resources", "HR Manager", "2023-01-10", sd2, dd2, 8.0));

            // 3. Amit Verma - Full Time Finance
            SalaryDetails sd3 = SalaryDetails.createValidated(65000, 26000, 13000, 3250, 1500, 1000);
            SalaryDeduction dd3 = SalaryDeduction.createValidated(7800, 200, 5200, 500);
            samples.add(new FullTimeEmployee("EMP103", "Amit Verma", 35, "9745632180",
                    "amit.verma@apex.com", "Finance", "Senior Financial Analyst", "2021-07-01", sd3, dd3, 10.0));

            // 4. Sneha Patel - Full Time Marketing
            SalaryDetails sd4 = SalaryDetails.createValidated(55000, 22000, 11000, 2750, 1500, 1000);
            SalaryDeduction dd4 = SalaryDeduction.createValidated(6600, 200, 3800, 500);
            samples.add(new FullTimeEmployee("EMP104", "Sneha Patel", 30, "9823456712",
                    "sneha.patel@apex.com", "Marketing", "Marketing Lead", "2023-06-20", sd4, dd4, 9.0));

            // 5. Vikram Singh - Part Time Operations Associate
            SalaryDetails sd5 = SalaryDetails.createValidated(0, 0, 0, 1500, 1000, 500);
            SalaryDeduction dd5 = SalaryDeduction.createValidated(0, 200, 800, 200);
            samples.add(new PartTimeEmployee("EMP105", "Vikram Singh", 24, "9934567812",
                    "vikram.singh@apex.com", "Operations", "Operations Associate", "2024-02-01", sd5, dd5, 400.0, 140));

            // 6. Ananya Roy - Part Time IT Support
            SalaryDetails sd6 = SalaryDetails.createValidated(0, 0, 0, 1200, 800, 400);
            SalaryDeduction dd6 = SalaryDeduction.createValidated(0, 200, 500, 200);
            samples.add(new PartTimeEmployee("EMP106", "Ananya Roy", 26, "9845612378",
                    "ananya.roy@apex.com", "Engineering", "QA Intern", "2024-05-15", sd6, dd6, 350.0, 120));

        } catch (InvalidSalaryException e) {
            System.err.println("Error creating default sample data: " + e.getMessage());
        }
        return samples;
    }
}
