
package CarSimulation;

import java.util.Random;

public class LeadTimeGenerator {

    private final int[] leadTimeValues;
    private final double[] probabilities;
    private final double[] cumulativeProbabilities;
    private final Random random;

    public LeadTimeGenerator(
            int[] leadTimeValues,
            double[] probabilities,
            long seed
    ) {
        if (leadTimeValues == null ||
                probabilities == null ||
                leadTimeValues.length == 0 ||
                leadTimeValues.length != probabilities.length) {
            throw new IllegalArgumentException(
                    "Lead time values and probabilities must have equal non-empty lengths."
            );
        }

        this.leadTimeValues = leadTimeValues.clone();
        this.probabilities = probabilities.clone();
        this.cumulativeProbabilities =
                new double[probabilities.length];

        this.random = new Random(seed);

        double sum = 0.0;

        for (int i = 0; i < probabilities.length; i++) {

            // FIX: Lead time must be positive.
            if (leadTimeValues[i] <= 0) {
                throw new IllegalArgumentException(
                        "Lead time must be positive."
                );
            }

            // FIX: Reject invalid probability values.
            if (!Double.isFinite(probabilities[i]) ||
                    probabilities[i] < 0.0) {
                throw new IllegalArgumentException(
                        "Probabilities must be finite and non-negative."
                );
            }

            sum += probabilities[i];
            cumulativeProbabilities[i] = Math.min(1.0, sum);
        }

        // FIX: Validate the complete probability distribution.
        if (Math.abs(sum - 1.0) > 1e-6) {
            throw new IllegalArgumentException(
                    "Probabilities must sum to 1.0. Current sum = " + sum
            );
        }

        cumulativeProbabilities[
                cumulativeProbabilities.length - 1
                ] = 1.0;
    }

    public int generateLeadTimeFromRandom(double u) {

        if (!Double.isFinite(u) || u < 0.0 || u >= 1.0) {
            throw new IllegalArgumentException(
                    "Random variate must be in [0.0, 1.0)."
            );
        }

        for (int i = 0; i < cumulativeProbabilities.length; i++) {
            if (u < cumulativeProbabilities[i]) {
                return leadTimeValues[i];
            }
        }

        return leadTimeValues[leadTimeValues.length - 1];
    }

    public double nextUniform() {
        return random.nextDouble();
    }

    public int nextLeadTime() {
        return generateLeadTimeFromRandom(nextUniform());
    }

    public int[] getLeadTimeValues() {
        return leadTimeValues.clone();
    }

    public double[] getProbabilities() {
        return probabilities.clone();
    }

    public double[] getCumulativeProbabilities() {
        return cumulativeProbabilities.clone();
    }
}
