
package statistics;

import BankSimulation.*;

public class RoutingTest {

    public static void main(String[] args) {

        BankQueues queues = new BankQueues();

        // FIX: Account Service customers always use Customer Service.
        Customer c1 = new Customer(1, 0, 0, "Account Service");
        queues.addCustomer(c1, true);

        check(
                "Customer Service Queue".equals(c1.getAssignedQueue()),
                "Account Service routing"
        );

        // FIX: Simulate a busy drive-in teller with two waiting spaces.
        Customer c2 = new Customer(2, 1, 1, "Deposit/Withdraw");
        queues.addCustomer(c2, true);

        check(
                "Drive-in Teller Queue".equals(c2.getAssignedQueue()),
                "First waiting car"
        );

        Customer c3 = new Customer(3, 1, 2, "Deposit/Withdraw");
        queues.addCustomer(c3, true);

        check(
                "Drive-in Teller Queue".equals(c3.getAssignedQueue()),
                "Second waiting car"
        );

        // FIX: A third waiting car must be redirected inside.
        Customer c4 = new Customer(4, 1, 3, "Deposit/Withdraw");
        queues.addCustomer(c4, true);

        check(
                "Inside Teller Queue".equals(c4.getAssignedQueue()),
                "Redirect when Drive-in waiting area is full"
        );

        // FIX: Move one waiting customer into service.
        queues.startDriveInService();

        check(
                queues.getDriveInWaitingCount() == 1,
                "Drive-in waiting count after service starts"
        );

        // FIX: One waiting space is now available.
        Customer c5 = new Customer(5, 1, 4, "Deposit/Withdraw");
        queues.addCustomer(c5, true);

        check(
                "Drive-in Teller Queue".equals(c5.getAssignedQueue()),
                "Drive-in waiting space becomes available"
        );

        System.out.println("------------------------------------");
        System.out.println("Routing tests finished.");
    }

    // FIX: Fail the test immediately when a condition is incorrect.
    public static void check(boolean condition, String testName) {

        if (condition) {
            System.out.println(testName + " : PASSED");
        } else {
            System.out.println(testName + " : FAILED");
            throw new AssertionError(testName);
        }
    }
}
