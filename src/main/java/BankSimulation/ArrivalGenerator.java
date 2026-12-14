
package BankSimulation;

import java.util.Random;

public class ArrivalGenerator {

    private final Random random;
    private double lastRandomNumber;

    public ArrivalGenerator() {
        this.random = new Random();
    }

    // FIX: Allow reproducible experiments using a seed.
    public ArrivalGenerator(long seed) {
        this.random = new Random(seed);
    }

    public double generateInterArrivalTime() {

        lastRandomNumber = random.nextDouble();

        // Assignment distribution: 0 min (15%).
        if (lastRandomNumber < 0.15) {
            return 0.0;
        }
        // 1 min (25%).
        else if (lastRandomNumber < 0.40) {
            return 1.0;
        }
        // 2 min (25%).
        else if (lastRandomNumber < 0.65) {
            return 2.0;
        }
        // 3 min (35%).
        else {
            return 3.0;
        }
    }

    public double getLastRandomNumber() {
        return lastRandomNumber;
    }
}
