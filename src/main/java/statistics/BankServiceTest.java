
package statistics;

import BankSimulation.BankServiceSimulation;

public class BankServiceTest {

    public static void main(String[] args) {

        System.out.println(
                "Running Bank Service & Statistics Verification Tests...\n"
        );

        // FIX: Baseline scenario has one server for each service channel.
        BankServiceSimulation sim =
                new BankServiceSimulation(1, 1, 1, 42L);

        // FIX: Use the assignment's discrete arrival distribution.
        sim.runSimulation(480.0);

        BankStatistics stats = sim.getStatistics();

        stats.printSummaryReport();

        // FIX: Use explicit checks instead of Java assertions,
        // which may be disabled unless -ea is enabled.
        check(
                stats.getOverallCustomersServed() > 0,
                "Customers were served"
        );

        check(
                stats.getOverallAverageWaitTime() >= 0,
                "Average waiting time is non-negative"
        );

        check(
                stats.getTotalSimulationTime() >= 480.0,
                "Simulation completed after the arrival period"
        );

        System.out.println(
                "\n[SUCCESS] All service & statistics verification tests passed!"
        );
    }

    private static void check(boolean condition, String testName) {

        if (condition) {
            System.out.println(testName + " : PASSED");
        } else {
            System.out.println(testName + " : FAILED");
            throw new AssertionError(testName);
        }
    }
}
