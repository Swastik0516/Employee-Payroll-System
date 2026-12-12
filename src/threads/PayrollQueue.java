package threads;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Thread-safe Producer-Consumer Queue for payroll processing tasks.
 * Demonstrates:
 * - Module 4: Queue interface and LinkedList collection
 * - Module 5: Inter-thread communication using synchronized, wait(), and notifyAll()
 * - Module 5: Race condition prevention in concurrent processing
 */
public class PayrollQueue {

    private final Queue<PayrollTask> taskQueue;
    private final int capacity;
    private boolean isFinished;

    public PayrollQueue(int capacity) {
        this.capacity = Math.max(5, capacity);
        this.taskQueue = new LinkedList<>(); // Module 4: LinkedList as Queue
        this.isFinished = false;
    }

    /**
     * Producer method: puts a task into the queue.
     * Waits if the queue has reached its maximum capacity.
     */
    public synchronized void produce(PayrollTask task) throws InterruptedException {
        while (taskQueue.size() >= capacity) {
            // Wait for consumers to consume
            wait();
        }
        taskQueue.offer(task);
        // Notify waiting worker threads that a new task is available
        notifyAll();
    }

    /**
     * Consumer method: retrieves a task from the queue.
     * Waits if the queue is empty and producer is still active.
     * Returns null if producer is finished and queue is completely empty.
     */
    public synchronized PayrollTask consume() throws InterruptedException {
        while (taskQueue.isEmpty() && !isFinished) {
            // Queue is empty, wait for tasks to be produced
            wait();
        }

        if (taskQueue.isEmpty() && isFinished) {
            return null; // Signals worker thread to terminate cleanly
        }

        PayrollTask task = taskQueue.poll();
        // Notify producer that space is now available
        notifyAll();
        return task;
    }

    /**
     * Signals that the producer has enqueued all employee tasks.
     */
    public synchronized void markFinished() {
        this.isFinished = true;
        notifyAll(); // Wake up all waiting consumers to let them terminate
    }

    public synchronized int size() {
        return taskQueue.size();
    }

    public synchronized boolean isEmpty() {
        return taskQueue.isEmpty();
    }
}
