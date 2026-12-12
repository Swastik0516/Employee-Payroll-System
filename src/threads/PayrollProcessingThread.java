package threads;

import model.PayrollRecord;
import java.util.List;

/**
 * Worker thread that consumes tasks from PayrollQueue, executes salary calculations,
 * and synchronizes results into a shared accumulator.
 * Demonstrates:
 * - Module 5: Runnable interface, Thread creation and lifecycle
 * - Module 5: start(), run(), sleep(), join(), and interrupt()
 * - Module 5: Synchronized blocks preventing race conditions
 */
public class PayrollProcessingThread implements Runnable {

    private final String workerName;
    private final PayrollQueue queue;
    private final List<PayrollRecord> sharedResultList;
    private final Object lockObject;

    private int tasksProcessedByThisWorker = 0;
    private double totalGrossProcessed = 0.0;
    private double totalNetProcessed = 0.0;

    public PayrollProcessingThread(String workerName, PayrollQueue queue,
                                   List<PayrollRecord> sharedResultList, Object lockObject) {
        this.workerName = workerName;
        this.queue = queue;
        this.sharedResultList = sharedResultList;
        this.lockObject = lockObject;
    }

    @Override
    public void run() {
        System.out.printf("[%s] Worker thread started. State: %s\n",
                workerName, Thread.currentThread().getState());

        try {
            while (true) {
                // Consume task from the synchronized blocking queue
                PayrollTask task = queue.consume();

                if (task == null) {
                    // Queue finished and empty -> worker exit
                    break;
                }

                // Execute payroll calculation
                task.execute();
                PayrollRecord record = task.getResult();

                // Simulate slight realistic computation time & demonstrate TIMED_WAITING
                Thread.sleep(40);

                // Synchronize write access to shared results list (Race condition prevention)
                synchronized (lockObject) {
                    sharedResultList.add(record);
                    tasksProcessedByThisWorker++;
                    totalGrossProcessed += record.getGrossSalary();
                    totalNetProcessed += record.getNetSalary();
                }

                System.out.printf("[%s] Processed: %s (%s) -> Net Pay: INR %.2f\n",
                        workerName, record.getEmployeeId(), record.getEmployeeName(), record.getNetSalary());
            }
        } catch (InterruptedException e) {
            System.err.printf("[%s] Thread interrupted during processing.\n", workerName);
            Thread.currentThread().interrupt(); // Restore interrupted status
        }

        System.out.printf("[%s] Finished work. Processed %d records. Terminating.\n",
                workerName, tasksProcessedByThisWorker);
    }

    public int getTasksProcessedByThisWorker() {
        return tasksProcessedByThisWorker;
    }

    public double getTotalGrossProcessed() {
        return totalGrossProcessed;
    }

    public double getTotalNetProcessed() {
        return totalNetProcessed;
    }

    public String getWorkerName() {
        return workerName;
    }
}
