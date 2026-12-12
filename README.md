# Enterprise Employee Payroll Management System

A comprehensive, modular, and academic-grade **Employee Payroll Management System** developed **exclusively using Core Java**. Designed for college academic submissions, project viva examinations, and practical demonstration of key Java syllabus modules.

---

## 🌟 Key Features

- **100% Pure Core Java**: No external frameworks (no Spring Boot, Hibernate) and no database servers (no SQL/MySQL/JDBC). Zero external setup required.
- **Robust File-Based Persistence**:
  - Employee and payroll data persist permanently in structured CSV files (`data/employees.csv`, `data/payroll_records.csv`).
  - Supports binary system snapshots (`data/payroll_backup.dat`) using Java Byte Streams (`FileInputStream`, `FileOutputStream`, `ObjectInputStream`, `ObjectOutputStream`).
- **Comprehensive OOP Architecture**:
  - Abstract base class (`Employee`) with concrete polymorphic subclasses (`FullTimeEmployee` and `PartTimeEmployee`).
  - Interface design with static and default methods (`PayrollCalculator`).
  - Encapsulated salary components (`SalaryDetails`, `SalaryDeduction`).
- **Multithreaded Payroll Processing Engine**:
  - Producer-Consumer architecture using custom `PayrollQueue` with thread synchronization (`synchronized`, `wait()`, `notifyAll()`).
  - Worker threads (`PayrollProcessingThread`) executing batch salary computations concurrently with race condition prevention.
  - Demonstrates thread lifecycle states (`NEW`, `RUNNABLE`, `TIMED_WAITING`, `TERMINATED`), `start()`, `run()`, `sleep()`, and `join()`.
- **Advanced Java Collections Framework**:
  - `ArrayList`: Sequential records and roster presentation.
  - `HashMap`: Fast $O(1)$ primary key lookup by Employee ID.
  - `HashSet`: Instant duplicate ID collision detection.
  - `TreeSet`: Naturally sorted employee IDs.
  - `LinkedHashSet`: Preserving insertion order of enterprise departments.
  - `LinkedHashMap`: Preserving sequential monthly payroll generation order.
  - `TreeMap`: Chronologically sorted historical payroll archives (`YYYY-MM`).
  - `LinkedList`: Operational audit log and FIFO task queue.
  - `Iterator` & `ListIterator`: Safe traversal and mutation during iteration.
  - `Comparable` & `Comparator`: Multi-attribute sorting (ID, Name, Salary, Department).
- **Modern Java 8+ Streams & Lambda API**:
  - Rich analytical queries: filtering employees above salary thresholds, departmental rosters, top-5 earners (`limit()`, `skip()`, `sorted()`).
  - Advanced aggregation using `Collectors.groupingBy()` and `Collectors.summarizingDouble()`.
  - Method references (`Employee::calculateNetSalary`, `System.out::println`).
- **Salary Slip Generator**:
  - Generates official, individual `.txt` salary slips formatted with ASCII borders in `salary_slips/`.
- **CSV Import & Export**:
  - Export active rosters and monthly payroll to `exports/` folder.
  - Import external employee rosters from CSV with comprehensive data validation.
- **Defensive Exception Handling**:
  - Custom checked exceptions: `InvalidEmployeeException`, `InvalidSalaryException`, `DuplicateEmployeeException`, `PayrollAlreadyProcessedException`.
  - Crash-proof console input parsing.

---

## 📁 Project Directory Structure

```
EmployeePayrollSystem/
│
├── bin/                                  # Compiled .class bytecode files
│
├── src/                                  # Pure Core Java source code
│   ├── Main.java                         # Interactive Menu-driven CLI entry point
│   │
│   ├── model/                            # Data Models & OOP Hierarchy
│   │   ├── Employee.java                 # Abstract base employee class (Comparable, Identifiable)
│   │   ├── FullTimeEmployee.java         # Subclass for permanent salaried staff
│   │   ├── PartTimeEmployee.java         # Subclass for hourly/contract staff
│   │   ├── SalaryDetails.java            # Earnings & allowances (Basic, HRA, DA, TA, Med, Other)
│   │   ├── SalaryDeduction.java          # Deductions (PF, Prof Tax, TDS, Other)
│   │   └── PayrollRecord.java            # Immutable historical payroll snapshot
│   │
│   ├── interfaces/                       # Contracts & Functional Interfaces
│   │   ├── Identifiable.java             # Functional interface for unique ID retrieval
│   │   └── PayrollCalculator.java        # Interface with default & static methods
│   │
│   ├── exceptions/                       # Custom Checked Exceptions
│   │   ├── InvalidEmployeeException.java
│   │   ├── InvalidSalaryException.java
│   │   ├── DuplicateEmployeeException.java
│   │   └── PayrollAlreadyProcessedException.java
│   │
│   ├── storage/                          # File Persistence & Generics
│   │   ├── FileDataManager.java          # FileReader/Writer, BufferedReader/Writer, Byte streams
│   │   └── GenericFileRepository.java    # Introductory Generics repository (T extends Identifiable)
│   │
│   ├── threads/                          # Concurrency & Multithreading
│   │   ├── PayrollTask.java              # Individual computation task
│   │   ├── PayrollQueue.java             # Synchronized queue with wait() & notifyAll()
│   │   └── PayrollProcessingThread.java  # Worker thread implementing Runnable
│   │
│   ├── service/                          # Business Logic Services
│   │   ├── EmployeeService.java          # CRUD, search, and collection management
│   │   ├── PayrollService.java           # Monthly payroll generation, slip generation, duplicate check
│   │   ├── SalaryCalculationService.java # Mathematical gross, deduction, net computation
│   │   └── ReportService.java            # Stream API analytics and aggregations
│   │
│   └── utils/                            # Helper Utilities
│       ├── InputValidator.java           # Regex & range validators for inputs
│       ├── EmployeeSorter.java           # Comparator strategies
│       ├── MatrixReportUtil.java         # Module 2: 2D Array Matrix report
│       └── SalarySlipGenerator.java      # Character stream slip exporter
│
├── data/                                 # Permanent Storage Files (Managed by Java)
│   ├── employees.csv                     # Active employee master records
│   ├── payroll_records.csv               # Historical processed payroll records
│   └── payroll_backup.dat                # Serialized binary backup snapshot
│
├── salary_slips/                         # Auto-generated formatted .txt salary slips
│   ├── SalarySlip_EMP101_11_2026.txt
│   └── ...
│
├── exports/                              # External CSV export outputs
│   └── employees_export.csv
│
├── docs/                                 # Academic Documentation
│   ├── PROJECT_DOCUMENTATION.md          # Full academic project report
│   └── VIVA_QUESTIONS_AND_ANSWERS.md     # Comprehensive viva Q&A guide
│
└── README.md                             # This file
```

---

## 🚀 How to Compile and Run

### Prerequisites
- Java Development Kit (JDK 8 or higher, e.g., JDK 11, JDK 17, JDK 21, or JDK 26).
- Operating System: Windows, macOS, or Linux.

### 1. Compile the Project
Open a terminal (PowerShell, Command Prompt, or Bash) in the project root directory and run:

```bash
# Windows (PowerShell)
javac -d bin (Get-ChildItem -Path src -Filter *.java -Recurse | Select-Object -ExpandProperty FullName)

# Linux / macOS / Git Bash
javac -d bin $(find src -name "*.java")
```

### 2. Run the Application
Launch the interactive console system with:

```bash
java -cp bin Main
```

### Run Regression Checks

The dependency-free `TestPayroll.java` harness exercises employee registration, duplicate detection, search, update/delete, salary validation and calculations, CSV reload, monthly payroll, duplicate-period protection, and service/report composition:

```bash
# Compile application and test harness
javac -d bin (Get-ChildItem -Path src -Filter *.java -Recurse | Select-Object -ExpandProperty FullName) TestPayroll.java

# Run the checks
java -cp bin TestPayroll
```

---

## 💻 Menu Navigation Overview

Upon launching, the system displays the Main Menu:

```
========================================
       EMPLOYEE PAYROLL SYSTEM          
========================================
 1. Employee Management
 2. Salary Management
 3. Generate Monthly Payroll
 4. View Payroll Records
 5. Generate Salary Slip
 6. Search Employee
 7. Employee Salary Reports (Stream API)
 8. Import/Export CSV & Backups
 9. Exit
========================================
Enter your choice (1-9):
```

### Submenu Highlights:
1. **Employee Management**:
   - Add new Full-Time or Part-Time employees with automatic or manual salary component setup.
   - View roster in tabular format with natural ordering (`Comparable`) or custom sorting (`Comparator`).
   - Update details or delete records safely using iterators.
2. **Salary Management**:
   - Inspect full allowance and deduction breakdowns.
   - Adjust individual components (Basic, HRA, DA, TA, Medical, PF, PT, TDS).
3. **Generate Monthly Payroll**:
   - Select month and year.
   - Choose between **Sequential** or **Multithreaded (Worker Threads)** processing.
   - Prevents duplicate runs for the same period. Automatically generates individual `.txt` salary slips.
4. **View Payroll Records**:
   - Review monthly disbursement rosters.
   - Inspect the **2D Departmental Summary Matrix** (Multidimensional array demonstration).
   - Search historical records or review the operational audit trail (`LinkedList`).
5. **Generate Salary Slip**:
   - Display on console and regenerate physical `.txt` files in `salary_slips/`.
6. **Search Employee**:
   - Case-insensitive substring searching by ID or Name.
7. **Employee Salary Reports (Streams & Lambdas)**:
   - Top 5 earners, salary thresholds, departmental analytics (`groupingBy`), distinct designations, outlier earners.
8. **Import/Export CSV & Backups**:
   - Export rosters and monthly payroll to CSV.
   - Create and restore binary snapshot backups (`payroll_backup.dat`) using Java Byte Streams.

---

## 📚 Syllabus Implementation Mapping

| Module | Core Java Concept | Concrete Implementation in Code |
| :--- | :--- | :--- |
| **Module 1** | OOP Concepts & Interfaces | `Employee` (Abstract), `FullTimeEmployee`, `PartTimeEmployee`, `PayrollCalculator` interface, `this` keyword, static variables (`COMPANY_NAME`), polymorphism in salary computation. |
| **Module 2** | Arrays, Strings, Wrappers | `MatrixReportUtil` (2D `double[][]` array), `StringBuilder` in slip generator, `String.format()` table alignment, `Double.parseDouble()`, `Integer.parseInt()`. |
| **Module 3** | Exception Handling | `InvalidEmployeeException`, `InvalidSalaryException`, `DuplicateEmployeeException`, `PayrollAlreadyProcessedException`, `try-with-resources`, multi-catch blocks. |
| **Module 4** | Collections Framework | `ArrayList`, `HashMap` (O(1) search), `HashSet` (unique IDs), `TreeSet` (sorted IDs), `LinkedHashSet` (departments), `LinkedHashMap` (records), `TreeMap` (monthly history), `Queue` (multithreading), `Iterator`, `ListIterator`, `Comparable`, `Comparator`. |
| **Module 5** | Multithreading & Synchronization | `PayrollProcessingThread` (`Runnable`), `PayrollQueue` (Producer-Consumer with `wait()`/`notifyAll()`), thread state monitoring, `synchronized` blocks preventing race conditions. |
| **Module 7** | Lambda Expressions & Streams | Stream pipeline: `filter()`, `map()`, `sorted()`, `distinct()`, `limit()`, `skip()`, `collect()`, `forEach()`, `Collectors.groupingBy()`, `Collectors.summarizingDouble()`. Introductory Generics: `GenericFileRepository<T>`. |
| **Module 8** | File Handling | Character streams: `FileReader`, `FileWriter`, `BufferedReader`, `BufferedWriter` for CSV and `.txt` salary slips. Byte streams: `FileInputStream`, `FileOutputStream`, `ObjectInputStream`, `ObjectOutputStream` for binary backups. |

---

## 📖 Academic Documentation

Detailed project documentation and college viva preparation materials are available in the `docs/` folder:
- [docs/PROJECT_DOCUMENTATION.md](docs/PROJECT_DOCUMENTATION.md): Complete technical specifications, system architecture, class documentation, test cases, and problem statement.
- [docs/VIVA_QUESTIONS_AND_ANSWERS.md](docs/VIVA_QUESTIONS_AND_ANSWERS.md): Complete viva question bank with model answers and code citations.

---

## ⚖️ License & Academic Notice

This project was built for academic evaluation, laboratory submissions, and viva examinations. Developed adhering strictly to Core Java principles without third-party frameworks.
