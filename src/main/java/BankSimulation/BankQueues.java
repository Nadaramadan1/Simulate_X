
package BankSimulation;

import java.util.LinkedList;
import java.util.Queue;

public class BankQueues {

    private final Queue<Customer> driveInQueue;
    private final Queue<Customer> insideBankQueue;
    private final Queue<Customer> customerServiceQueue;

    // FIX: The two spaces are for waiting cars, excluding the car in service.
    private static final int DRIVE_IN_CAPACITY = 2;

    public BankQueues() {
        driveInQueue = new LinkedList<>();
        insideBankQueue = new LinkedList<>();
        customerServiceQueue = new LinkedList<>();
    }

    // FIX: Receive teller status to route customers correctly.
    public void addCustomer(Customer customer, boolean driveInBusy) {

        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }

        if ("Account Service".equalsIgnoreCase(customer.getCustomerType())) {
            customer.setAssignedQueue("Customer Service Queue");
            customerServiceQueue.add(customer);
        } else {

            // FIX: A free drive-in teller can serve the customer immediately.
            if (!driveInBusy) {
                customer.setAssignedQueue("Drive-in Teller Queue");
                driveInQueue.add(customer);
            } else if (driveInQueue.size() < DRIVE_IN_CAPACITY) {
                customer.setAssignedQueue("Drive-in Teller Queue");
                driveInQueue.add(customer);
            } else {
                // FIX: Use the exact queue name used by BankStatistics.
                customer.setAssignedQueue("Inside Teller Queue");
                insideBankQueue.add(customer);
            }
        }
    }

    // FIX: Keep the original method for compatibility.
    // It assumes the teller is busy because its status is not supplied.
    public void addCustomer(Customer customer) {
        addCustomer(customer, true);
    }

    public Customer startDriveInService() {
        return driveInQueue.poll();
    }

    public Customer startInsideBankService() {
        return insideBankQueue.poll();
    }

    public Customer startCustomerService() {
        return customerServiceQueue.poll();
    }

    public int getDriveInWaitingCount() {
        return driveInQueue.size();
    }

    public int getInsideBankWaitingCount() {
        return insideBankQueue.size();
    }

    public int getCustomerServiceWaitingCount() {
        return customerServiceQueue.size();
    }

    public boolean isDriveInFull() {
        return driveInQueue.size() >= DRIVE_IN_CAPACITY;
    }
}
