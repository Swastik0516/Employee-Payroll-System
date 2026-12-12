package utils;

import model.Employee;
import java.util.Comparator;

/**
 * Provides diverse sorting strategies for Employee records.
 * Demonstrates:
 * - Module 4: Comparator interface, Collections.sort()
 * - Module 7: Lambda expressions and Method References in Comparators
 */
public final class EmployeeSorter {

    private EmployeeSorter() {}

    /**
     * Sorts employees by ID in ascending order.
     */
    public static final Comparator<Employee> BY_ID_ASC =
            (e1, e2) -> e1.getEmployeeId().compareToIgnoreCase(e2.getEmployeeId());

    /**
     * Sorts employees by Name alphabetically.
     */
    public static final Comparator<Employee> BY_NAME_ASC =
            (e1, e2) -> e1.getName().compareToIgnoreCase(e2.getName());

    /**
     * Sorts employees by Basic Salary descending.
     */
    public static final Comparator<Employee> BY_BASIC_SALARY_DESC =
            (e1, e2) -> Double.compare(e2.getBasicSalary(), e1.getBasicSalary());

    /**
     * Sorts employees by Gross Salary descending.
     */
    public static final Comparator<Employee> BY_GROSS_SALARY_DESC =
            (e1, e2) -> Double.compare(e2.calculateGrossSalary(), e1.calculateGrossSalary());

    /**
     * Sorts employees by Net Salary descending (Top Earners).
     */
    public static final Comparator<Employee> BY_NET_SALARY_DESC =
            (e1, e2) -> Double.compare(e2.calculateNetSalary(), e1.calculateNetSalary());

    /**
     * Sorts employees by Department, then by Name within Department.
     */
    public static final Comparator<Employee> BY_DEPARTMENT_THEN_NAME =
            Comparator.comparing(Employee::getDepartment, String.CASE_INSENSITIVE_ORDER)
                      .thenComparing(Employee::getName, String.CASE_INSENSITIVE_ORDER);
}
