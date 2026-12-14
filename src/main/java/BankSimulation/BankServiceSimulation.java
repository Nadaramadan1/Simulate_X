
package BankSimulation;

import statistics.BankStatistics;
import java.util.*;

public class BankServiceSimulation {

    private final List<BankServer> servers;
    private final ServiceTimeGenerator serviceGenerator;
    private final Random arrivalRandom;
    private final Random customerTypeRandom;
    private final BankStatistics statistics;

    private final Queue<Customer> driveInQueue = new LinkedList<>();
    private final Queue<Customer> insideQueue = new LinkedList<>();
    private final Queue<Customer> customerServiceQueue = new LinkedList<>();

    private double currentTime;
    private int nextCustomerId;
    private boolean hasRun;

    public BankServiceSimulation(int driveInServers, int insideServers,
                                 int csServers, long seed) {

        // FIX: Every service channel must have at least one server.
        if (driveInServers < 1 || insideServers < 1 || csServers < 1) {
            throw new IllegalArgumentException(
                    "Each bank service channel must have at least one server."
            );
        }

        this.servers = new ArrayList<>();
        this.serviceGenerator = new ServiceTimeGenerator(seed);

        // FIX: Separate random generators make experiments reproducible.
        this.arrivalRandom = new Random(seed + 1);
        this.customerTypeRandom = new Random(seed + 2);

        this.statistics = new BankStatistics();
        this.hasRun = false;

        int id = 1;

        for (int i = 0; i < driveInServers; i++) {
            servers.add(new BankServer(id++, "Drive-in Teller Queue"));
        }

        for (int i = 0; i < insideServers; i++) {
            servers.add(new BankServer(id++, "Inside Teller Queue"));
        }

        for (int i = 0; i < csServers; i++) {
            servers.add(new BankServer(id++, "Customer Service Queue"));
        }
    }

    // FIX: Duration represents the customer arrival period, not an arrival rate.
    public void runSimulation(double simulationDurationMinutes) {

        if (hasRun) {
            throw new IllegalStateException(
                    "Create a new BankServiceSimulation object for each run."
            );
        }

        if (simulationDurationMinutes < 0 ||
                !Double.isFinite(simulationDurationMinutes)) {
            throw new IllegalArgumentException(
                    "Invalid simulation duration."
            );
        }

        hasRun = true;
        currentTime = 0.0;
        nextCustomerId = 1;

        // FIX: The first customer arrives at time zero.
        double nextArrivalTime = 0.0;
        double nextArrivalRandomNumber = -1.0;
        double nextInterArrivalTime = 0.0;

        boolean firstArrival = true;

        while (true) {

            BankServer nextFinishingServer = getNextFinishingServer();

            double nextServiceCompletionTime =
                    nextFinishingServer != null
                            ? nextFinishingServer.getServiceEndTime()
                            : Double.POSITIVE_INFINITY;

            // FIX: Process arrivals only during the selected arrival period.
            if (nextArrivalTime <= simulationDurationMinutes &&
                    nextArrivalTime <= nextServiceCompletionTime) {

                currentTime = nextArrivalTime;

                // FIX: Pass the actual arrival random number and time gap.
                handleArrival(
                        nextArrivalRandomNumber,
                        nextInterArrivalTime,
                        firstArrival
                );

                firstArrival = false;

                // FIX: Generate the next customer's inter-arrival observation.
                nextInterArrivalTime = generateInterArrivalTime();
                nextArrivalRandomNumber = lastArrivalRandomNumber;

                nextArrivalTime = currentTime + nextInterArrivalTime;

            } else if (nextFinishingServer != null) {

                // FIX: Finish all remaining services after the arrival period.
                currentTime = nextServiceCompletionTime;
                handleDeparture(nextFinishingServer);

            } else {
                break;
            }
        }

        // FIX: Final time includes service completion for the last customer.
        statistics.setTotalSimulationTime(currentTime);
        statistics.setServers(servers);
    }

    // FIX: Keep the old signature temporarily for compatibility.
    // The arrival rate is ignored because the assignment specifies a discrete distribution.
    @Deprecated
    public void runSimulation(double simulationDurationMinutes,
                              double ignoredArrivalRate) {
        runSimulation(simulationDurationMinutes);
    }

    // FIX: Store the random number associated with the generated arrival gap.
    private double lastArrivalRandomNumber;

    private void handleArrival(double arrivalRandomNumber,
                               double interArrivalTime,
                               boolean firstArrival) {

        // Assignment: 30% Account Service, 70% Deposit/Withdraw.
        double typeRandomNumber = customerTypeRandom.nextDouble();

        String serviceType = typeRandomNumber < 0.30
                ? "Account Service"
                : "Deposit/Withdraw";

        // FIX: Record only actual gaps between consecutive arrivals.
        // The first customer has no previous arrival.
        if (!firstArrival) {
            statistics.recordInterArrivalTime(interArrivalTime);
        }

        // FIX: Store the real arrival random number and inter-arrival time.
        Customer customer = new Customer(
                nextCustomerId++,
                arrivalRandomNumber,
                typeRandomNumber,
                interArrivalTime,
                currentTime,
                serviceType
        );

        String targetQueue;

        if ("Account Service".equals(serviceType)) {

            targetQueue = "Customer Service Queue";

        } else {

            // Try the drive-in teller first.
            BankServer freeDriveInServer =
                    findAvailableServer("Drive-in Teller Queue");

            if (freeDriveInServer != null) {
                targetQueue = "Drive-in Teller Queue";

            } else if (driveInQueue.size() < 2) {

                // FIX: Two waiting cars are allowed, excluding the car in service.
                targetQueue = "Drive-in Teller Queue";

            } else {

                // The drive-in waiting area is full.
                targetQueue = "Inside Teller Queue";
            }
        }

        customer.setAssignedQueue(targetQueue);

        BankServer freeServer = findAvailableServer(targetQueue);

        if (freeServer != null) {

            startCustomerService(freeServer, customer, 0.0);

        } else {

            enqueueCustomer(customer, targetQueue);
        }
    }

    private void handleDeparture(BankServer server) {

        server.finishService();

        String queueType = server.getQueueType();
        Queue<Customer> queue = getQueueByName(queueType);

        if (!queue.isEmpty()) {

            Customer nextCustomer = queue.poll();

            // FIX: Waiting time is measured from arrival until service starts.
            double waitTime =
                    currentTime - nextCustomer.getArrivalTime();

            startCustomerService(server, nextCustomer, waitTime);
        }
    }

    // FIX: Keep all service-start and statistics recording in one method.
    private void startCustomerService(BankServer server,
                                      Customer customer,
                                      double waitTime) {

        double serviceTime =
                serviceGenerator.generateServiceTime(
                        customer.getCustomerType()
                );

        server.startService(customer, currentTime, serviceTime);

        statistics.recordCustomerService(
                server.getQueueType(),
                waitTime,
                serviceTime
        );
    }

    // FIX: Assignment's discrete inter-arrival distribution.
    private double generateInterArrivalTime() {

        lastArrivalRandomNumber = arrivalRandom.nextDouble();

        if (lastArrivalRandomNumber < 0.15) {
            return 0.0;

        } else if (lastArrivalRandomNumber < 0.40) {
            return 1.0;

        } else if (lastArrivalRandomNumber < 0.65) {
            return 2.0;

        } else {
            return 3.0;
        }
    }

    private void enqueueCustomer(Customer customer, String queueName) {

        Queue<Customer> queue = getQueueByName(queueName);

        queue.add(customer);

        statistics.updateMaxQueueLength(
                queueName,
                queue.size()
        );
    }

    private Queue<Customer> getQueueByName(String queueName) {

        if ("Drive-in Teller Queue".equals(queueName)) {
            return driveInQueue;
        }

        if ("Customer Service Queue".equals(queueName)) {
            return customerServiceQueue;
        }

        if ("Inside Teller Queue".equals(queueName)) {
            return insideQueue;
        }

        // FIX: Reject unknown queue names instead of silently routing them.
        throw new IllegalArgumentException(
                "Unknown queue: " + queueName
        );
    }

    private BankServer findAvailableServer(String queueType) {

        for (BankServer server : servers) {

            if (!server.isBusy() &&
                    server.getQueueType().equals(queueType)) {
                return server;
            }
        }

        return null;
    }

    private BankServer getNextFinishingServer() {

        BankServer earliest = null;
        double minTime = Double.POSITIVE_INFINITY;

        for (BankServer server : servers) {

            if (server.isBusy() &&
                    server.getServiceEndTime() < minTime) {

                minTime = server.getServiceEndTime();
                earliest = server;
            }
        }

        return earliest;
    }

    public BankStatistics getStatistics() {
        return statistics;
    }
}
