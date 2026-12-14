
package CarSimulation;

import java.util.Random;

public class DemandGenerator {

    private final int[] demandValues;
    private final double[] probabilities;
    private final double[] cumulativeProbabilities;
    private final Random random;

    public DemandGenerator(int[] demandValues, double[] probabilities, long seed) {

        if (demandValues == null || probabilities == null
                || demandValues.length == 0
                || demandValues.length != probabilities.length) {
            throw new IllegalArgumentException(
                    "Demand values and probabilities must be non-empty and of equal length.");
        }

        this.demandValues = demandValues.clone();
        this.probabilities = probabilities.clone();
        this.cumulativeProbabilities = new double[probabilities.length];
        this.random = new Random(seed);

        double sum = 0.0;

        for (int i = 0; i < probabilities.length; i++) {

            // FIX: Demand values cannot be negative.
            if (demandValues[i] < 0) {
                throw new IllegalArgumentException("Demand cannot be negative.");
            }

            // FIX: Probabilities must be finite and non-negative.
            if (!Double.isFinite(probabilities[i]) || probabilities[i] < 0.0) {
                throw new IllegalArgumentException("Invalid probability value.");
            }

            sum += probabilities[i];
            cumulativeProbabilities[i] = Math.min(1.0, sum);
        }

        if (Math.abs(sum - 1.0) > 1e-6) {
            throw new IllegalArgumentException(
                    "Probabilities must sum to 1.0 (current sum = " + sum + ").");
        }

        cumulativeProbabilities[cumulativeProbabilities.length - 1] = 1.0;
    }

    public int generateDemandFromRandom(double u) {

        if (!Double.isFinite(u) || u < 0.0 || u >= 1.0) {
            throw new IllegalArgumentException(
                    "Random variate u must be in [0.0, 1.0).");
        }

        for (int i = 0; i < cumulativeProbabilities.length; i++) {
            if (u < cumulativeProbabilities[i]) {
                return demandValues[i];
            }
        }

        return demandValues[demandValues.length - 1];
    }

    public double nextUniform() {
        return random.nextDouble();
    }

    public int nextDemand() {
        return generateDemandFromRandom(nextUniform());
    }

    public int[] getDemandValues() {
        return demandValues.clone();
    }

    public double[] getProbabilities() {
        return probabilities.clone();
    }

    public double[] getCumulativeProbabilities() {
        return cumulativeProbabilities.clone();
    }
}
