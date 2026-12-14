
package BankSimulation;

import java.util.Random;

public class ServiceTimeGenerator {

    private final Random random;

    public ServiceTimeGenerator() {
        this.random = new Random();
    }

    public ServiceTimeGenerator(long seed) {
        this.random = new Random(seed);
    }

    public double generateServiceTime(String serviceType) {

        double randomNumber = random.nextDouble();

        // FIX: Account Service must follow the discrete
        // distribution specified in the assignment:
        // 4 minutes (0.20), 6 minutes (0.50), 8 minutes (0.30).

        if ("Account Service".equalsIgnoreCase(serviceType)) {

            if (randomNumber < 0.20) {
                return 4.0;
            } else if (randomNumber < 0.70) {
                return 6.0;
            } else {
                return 8.0;
            }
        }

        // FIX: Both tellers must follow the same discrete
        // service-time distribution:
        // 2 minutes (0.20), 3 minutes (0.30), 4 minutes (0.50).

        if ("Deposit/Withdraw".equalsIgnoreCase(serviceType)) {

            if (randomNumber < 0.20) {
                return 2.0;
            } else if (randomNumber < 0.50) {
                return 3.0;
            } else {
                return 4.0;
            }
        }

        // FIX: Do not silently generate an incorrect service time
        // for an unsupported customer type.
        throw new IllegalArgumentException(
                "Unsupported service type: " + serviceType
        );
    }
}
