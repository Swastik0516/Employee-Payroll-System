package service;

import exceptions.DuplicateEmployeeException;
import exceptions.InvalidEmployeeException;
import exceptions.InvalidSalaryException;
import model.Employee;
import model.SalaryDeduction;
import model.SalaryDetails;
import storage.FileDataManager;
import utils.InputValidator;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service managing all Employee CRUD operations, search, and validation.
 * Demonstrates:
 * - Module 4: ArrayList, HashMap, HashSet, TreeSet, LinkedHashSet, Iterator, ListIterator
 * - Module 3: Exception Propagation (throw/throws), Multi-catch
 * - Module 8: File persistence integration
 */
public class EmployeeService {

    // Module 4: Diverse collection structures for varied operational efficiencies
    private final List<Employee> employeeList;            // Sequential ordered access (ArrayList)
    private final Map<String, Employee> employeeMap;        // O(1) primary key lookup (HashMap)
    private final Set<String> uniqueIdSet;                 // O(1) duplicate collision check (HashSet)
    private final SortedSet<String> sortedIdSet;           // Natural order sorted IDs (TreeSet)
    private final Set<String> departmentSet;               // Insertion-order department list (LinkedHashSet)

    private final FileDataManager fileDataManager;

    public EmployeeService(FileDataManager fileDataManager) {
        this.fileDataManager = fileDataManager;
        this.employeeList = new ArrayList<>();
        this.employeeMap = new HashMap<>();
        this.uniqueIdSet = new HashSet<>();
        this.sortedIdSet = new TreeSet<>();
        this.departmentSet = new LinkedHashSet<>();

        // Load existing employees from file persistence on startup
        loadAndInitialize();
    }

    /**
     * Initializes in-memory collections from permanent file storage.
     */
    private void loadAndInitialize() {
        List<Employee> loaded = fileDataManager.loadEmployees();
        employeeList.clear();
        employeeMap.clear();
        uniqueIdSet.clear();
        sortedIdSet.clear();
        departmentSet.clear();

        for (Employee emp : loaded) {
            employeeList.add(emp);
            employeeMap.put(emp.getEmployeeId(), emp);
            uniqueIdSet.add(emp.getEmployeeId());
            sortedIdSet.add(emp.getEmployeeId());
            departmentSet.add(emp.getDepartment());
        }

        Employee.setTotalEmployeeCount(employeeList.size());
    }

    /**
     * Adds a new employee into the system.
     * Prevents duplicate employee IDs using HashSet.
     */
    public synchronized void addEmployee(Employee employee)
            throws DuplicateEmployeeException, InvalidEmployeeException, IOException {
        if (employee == null) {
            throw new InvalidEmployeeException("Employee object cannot be null.");
        }

        String id = InputValidator.validateEmployeeId(employee.getEmployeeId());

        // Check uniqueness using HashSet
        if (uniqueIdSet.contains(id)) {
            throw new DuplicateEmployeeException("Employee with ID '" + id + "' already exists in the system.");
        }

        // Validate basic fields
        InputValidator.validateName(employee.getName());
        InputValidator.validateAge(employee.getAge());
        InputValidator.validatePhone(employee.getContactNumber());
        InputValidator.validateEmail(employee.getEmail());
        InputValidator.validateDate(employee.getJoiningDate());

        List<Employee> updatedEmployees = new ArrayList<>(employeeList);
        updatedEmployees.add(employee);
        fileDataManager.saveEmployees(updatedEmployees);

        // Add to all collections only after persistence succeeds
        employeeList.add(employee);
        employeeMap.put(id, employee);
        uniqueIdSet.add(id);
        sortedIdSet.add(id);
        departmentSet.add(employee.getDepartment());

    }

    /**
     * Updates an existing employee's details.
     */
    public synchronized boolean updateEmployee(Employee updated)
            throws InvalidEmployeeException, IOException {
        if (updated == null) {
            throw new InvalidEmployeeException("Updated employee object cannot be null.");
        }

        String id = updated.getEmployeeId();
        if (!employeeMap.containsKey(id)) {
            throw new InvalidEmployeeException("Cannot update. Employee with ID '" + id + "' not found.");
        }

        // Validate updated fields
        InputValidator.validateName(updated.getName());
        InputValidator.validateAge(updated.getAge());
        InputValidator.validatePhone(updated.getContactNumber());
        InputValidator.validateEmail(updated.getEmail());
        InputValidator.validateDate(updated.getJoiningDate());

        List<Employee> updatedEmployees = new ArrayList<>(employeeList);
        for (int i = 0; i < updatedEmployees.size(); i++) {
            if (updatedEmployees.get(i).getEmployeeId().equalsIgnoreCase(id)) {
                updatedEmployees.set(i, updated);
                break;
            }
        }
        fileDataManager.saveEmployees(updatedEmployees);

        // Update in List using ListIterator (Demonstrates Module 4: ListIterator)
        ListIterator<Employee> it = employeeList.listIterator();
        while (it.hasNext()) {
            Employee current = it.next();
            if (current.getEmployeeId().equalsIgnoreCase(id)) {
                it.set(updated);
                break;
            }
        }

        // Update in Map
        employeeMap.put(id, updated);
        departmentSet.add(updated.getDepartment());

        return true;
    }

    /**
     * Deletes an employee by ID using Iterator.
     * Demonstrates Module 4: Iterator.remove() for safe removal during iteration.
     */
    public synchronized boolean deleteEmployee(String employeeId) throws InvalidEmployeeException, IOException {
        String id = InputValidator.validateEmployeeId(employeeId);

        if (!employeeMap.containsKey(id)) {
            throw new InvalidEmployeeException("Cannot delete. Employee with ID '" + id + "' does not exist.");
        }

        List<Employee> updatedEmployees = new ArrayList<>(employeeList);
        updatedEmployees.removeIf(emp -> emp.getEmployeeId().equalsIgnoreCase(id));
        fileDataManager.saveEmployees(updatedEmployees);

        // Remove using Iterator
        Iterator<Employee> it = employeeList.iterator();
        while (it.hasNext()) {
            Employee emp = it.next();
            if (emp.getEmployeeId().equalsIgnoreCase(id)) {
                it.remove(); // Safe removal
                break;
            }
        }

        // Remove from other collections
        employeeMap.remove(id);
        uniqueIdSet.remove(id);
        sortedIdSet.remove(id);

        // Rebuild department set
        departmentSet.clear();
        for (Employee emp : employeeList) {
            departmentSet.add(emp.getDepartment());
        }

        return true;
    }

    /**
     * Retrieves employee by ID in O(1) time using HashMap.
     */
    public Optional<Employee> getEmployeeById(String employeeId) {
        if (employeeId == null) return Optional.empty();
        return Optional.ofNullable(employeeMap.get(employeeId.trim().toUpperCase()));
    }

    /**
     * Searches employees by ID or Name (case-insensitive substring match).
     * Demonstrates Module 2: String search (contains, toLowerCase).
     */
    public List<Employee> searchEmployees(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllEmployees();
        }
        String q = query.trim().toLowerCase();
        return employeeList.stream()
                .filter(e -> e.getEmployeeId().toLowerCase().contains(q) || e.getName().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    /**
     * Configures/updates allowance details for an employee.
     */
    public synchronized void updateAllowances(String employeeId, SalaryDetails newAllowances)
            throws InvalidEmployeeException, InvalidSalaryException, IOException {
        Employee emp = getEmployeeById(employeeId)
                .orElseThrow(() -> new InvalidEmployeeException("Employee ID '" + employeeId + "' not found."));

        emp.setSalaryDetails(newAllowances);
        saveToDisk();
    }

    /**
     * Configures/updates deduction details for an employee.
     */
    public synchronized void updateDeductions(String employeeId, SalaryDeduction newDeductions)
            throws InvalidEmployeeException, InvalidSalaryException, IOException {
        Employee emp = getEmployeeById(employeeId)
                .orElseThrow(() -> new InvalidEmployeeException("Employee ID '" + employeeId + "' not found."));

        emp.setSalaryDeduction(newDeductions);
        saveToDisk();
    }

    /**
     * Returns an unmodifiable list of all employees.
     */
    public List<Employee> getAllEmployees() {
        return Collections.unmodifiableList(employeeList);
    }

    /**
     * Returns a sorted copy of employees according to the given Comparator.
     * Demonstrates Module 4: Collections.sort() with Comparator.
     */
    public List<Employee> getSortedEmployees(Comparator<Employee> comparator) {
        List<Employee> sorted = new ArrayList<>(employeeList);
        sorted.sort(comparator);
        return sorted;
    }

    /**
     * Returns all unique department names in insertion order.
     */
    public Set<String> getAllDepartments() {
        return Collections.unmodifiableSet(departmentSet);
    }

    /**
     * Returns all employee IDs in natural sorted order using TreeSet.
     */
    public SortedSet<String> getSortedEmployeeIds() {
        return Collections.unmodifiableSortedSet(sortedIdSet);
    }

    /**
     * Exports current employee database to external CSV.
     */
    public void exportToCsv(File destination) throws IOException {
        fileDataManager.exportEmployeesToCsv(employeeList, destination);
    }

    /**
     * Imports employees from an external CSV file and merges them into storage.
     */
    public int importFromCsv(File source) throws IOException, InvalidEmployeeException {
        List<Employee> imported = fileDataManager.importEmployeesFromCsv(source);
        int addedCount = 0;
        for (Employee emp : imported) {
            if (!uniqueIdSet.contains(emp.getEmployeeId())) {
                employeeList.add(emp);
                employeeMap.put(emp.getEmployeeId(), emp);
                uniqueIdSet.add(emp.getEmployeeId());
                sortedIdSet.add(emp.getEmployeeId());
                departmentSet.add(emp.getDepartment());
                addedCount++;
            }
        }
        if (addedCount > 0) {
            saveToDisk();
        }
        return addedCount;
    }

    /**
     * Persists all employees to data/employees.csv.
     */
    public synchronized void saveToDisk() throws IOException {
        fileDataManager.saveEmployees(employeeList);
    }

    public int getEmployeeCount() {
        return employeeList.size();
    }
}
