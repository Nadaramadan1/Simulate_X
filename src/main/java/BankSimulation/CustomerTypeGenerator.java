
package BankSimulation;

import java.util.Random;

public class CustomerTypeGenerator {

    private final Random random;
    private double lastRandomNumber;

    public CustomerTypeGenerator() {
        this.random = new Random();
    }

    // FIX: Allow reproducible experiments using a seed.
    public CustomerTypeGenerator(long seed) {
        this.random = new Random(seed);
    }

    public String generateCustomerType() {

        lastRandomNumber = random.nextDouble();

        // Assignment distribution: Account Service (30%).
        if (lastRandomNumber < 0.30) {
            return "Account Service";
        }

        // Deposit/Withdraw (70%).
        return "Deposit/Withdraw";
    }

    public double getLastRandomNumber() {
        return lastRandomNumber;
    }
}
