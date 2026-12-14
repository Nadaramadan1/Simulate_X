
package BankSimulation;

public class BankServer {

    private final int serverId;
    private final String queueType;
    private boolean busy;
    private Customer currentCustomer;
    private double serviceEndTime;
    private double totalBusyTime;
    private int customerServed;

    // FIX: Track when the current service started.
    private double serviceStartTime;

    public BankServer(int serverId, String queueType) {
        this.serverId = serverId;
        this.queueType = queueType;
        this.busy = false;
        this.currentCustomer = null;
        this.serviceEndTime = Double.POSITIVE_INFINITY;
        this.totalBusyTime = 0.0;
        this.customerServed = 0;
        this.serviceStartTime = 0.0;
    }

    public void startService(Customer customer, double currentTime,
                             double serviceDuration) {

        // FIX: Prevent starting another service while this server is busy.
        if (busy) {
            throw new IllegalStateException("Server is already busy.");
        }

        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }

        // FIX: Validate both service duration and current simulation time.
        if (serviceDuration <= 0 || !Double.isFinite(serviceDuration)
                || currentTime < 0 || !Double.isFinite(currentTime)) {
            throw new IllegalArgumentException("Invalid service time or current time");
        }

        this.currentCustomer = customer;
        this.busy = true;
        this.serviceStartTime = currentTime;
        this.serviceEndTime = currentTime + serviceDuration;

        // FIX: Count customers when their service starts.
        this.customerServed++;
    }

    public Customer finishService() {
        Customer finished = this.currentCustomer;

        // FIX: Add completed service duration exactly once.
        if (busy) {
            totalBusyTime += serviceEndTime - serviceStartTime;
        }

        this.currentCustomer = null;
        this.busy = false;
        this.serviceEndTime = Double.POSITIVE_INFINITY;
        this.serviceStartTime = 0.0;

        return finished;
    }

    public boolean isBusy() {
        return busy;
    }

    public int getServerId() {
        return serverId;
    }

    public String getQueueType() {
        return queueType;
    }

    public Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public double getServiceEndTime() {
        return serviceEndTime;
    }

    public double getTotalBusyTime() {
        return totalBusyTime;
    }

    public int getCustomerServed() {
        return customerServed;
    }

    public double getUtilization(double totalSimulationTime) {
        if (totalSimulationTime <= 0) return 0.0;

        // FIX: Include an unfinished service if the simulation ends while busy.
        double busyTime = getBusyTimeUntil(totalSimulationTime);

        return Math.min(
                (busyTime / totalSimulationTime) * 100.0,
                100.0
        );
    }

    // FIX: Calculate busy time up to the requested simulation end.
    private double getBusyTimeUntil(double simulationEndTime) {
        if (!busy) {
            return totalBusyTime;
        }

        double currentServiceBusyTime =
                Math.max(0.0, simulationEndTime - serviceStartTime);

        return totalBusyTime + currentServiceBusyTime;
    }

    public double getTotalIdleTime(double totalSimulationTime) {
        if (totalSimulationTime <= 0) return 0.0;

        double busyTime = getBusyTimeUntil(totalSimulationTime);

        return Math.max(0.0, totalSimulationTime - busyTime);
    }

    public double getIdlePercentage(double totalSimulationTime) {
        if (totalSimulationTime <= 0) return 0.0;

        return (getTotalIdleTime(totalSimulationTime)
                / totalSimulationTime) * 100.0;
    }
}
