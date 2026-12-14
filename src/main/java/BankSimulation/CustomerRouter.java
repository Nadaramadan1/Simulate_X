
package BankSimulation;

public class CustomerRouter {

    private static final int DRIVE_IN_CAPACITY = 2;

    // FIX: Keep the original method for compatibility with existing code.
    public String assignQueue(Customer customer, int driveInWaitingCount) {
        return assignQueue(customer, driveInWaitingCount, true);
    }

    // FIX: Consider whether the drive-in teller is busy before routing.
    public String assignQueue(
            Customer customer,
            int driveInWaitingCount,
            boolean driveInBusy
    ) {

        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }

        if ("Account Service".equalsIgnoreCase(customer.getCustomerType())) {
            return "Customer Service Queue";
        }

        // FIX: If the teller is free, the customer can start service directly.
        if (!driveInBusy) {
            return "Drive-in Teller Queue";
        }

        // FIX: Two additional waiting cars are allowed besides the car being served.
        if (driveInWaitingCount < DRIVE_IN_CAPACITY) {
            return "Drive-in Teller Queue";
        }

        // FIX: Use the exact queue name expected by BankStatistics.
        return "Inside Teller Queue";
    }
}
