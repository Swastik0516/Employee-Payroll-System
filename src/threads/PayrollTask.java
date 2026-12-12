package threads;

import model.Employee;
import model.PayrollRecord;

/**
 * Encapsulates an individual employee payroll calculation task.
 * Demonstrates:
 * - Module 5: Multithreading task definition
 */
public class PayrollTask {
    private final Employee employee;
    private final int month;
    private final int year;
    private PayrollRecord result;

    public PayrollTask(Employee employee, int month, int year) {
        this.employee = employee;
        this.month = month;
        this.year = year;
    }

    /**
     * Executes the payroll calculation for this task.
     */
    public void execute() {
        if (employee != null) {
            this.result = PayrollRecord.createFromEmployee(employee, month, year);
        }
    }

    public Employee getEmployee() {
        return employee;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }

    public PayrollRecord getResult() {
        return result;
    }
}
