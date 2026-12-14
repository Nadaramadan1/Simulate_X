
package statistics;

import BankSimulation.BankServer;
import java.util.*;

public class BankStatistics {

    private final Map<String, List<Double>> waitTimeByQueue = new HashMap<>();
    private final Map<String, List<Double>> serviceTimeByQueue = new HashMap<>();
    private final Map<String, Integer> maxQueueLengths = new HashMap<>();

    // FIX: Track customers who actually waited in each queue.
    private final Map<String, Integer> customersWaitedByQueue = new HashMap<>();

    // FIX: Store inter-arrival observations for comparison with the theoretical mean.
    private final List<Double> interArrivalTimes = new ArrayList<>();

    private List<BankServer> servers = new ArrayList<>();
    private double totalSimulationTime = 0.0;

    public BankStatistics() {

        String[] queues = {
                "Drive-in Teller Queue",
                "Inside Teller Queue",
                "Customer Service Queue"
        };

        for (String q : queues) {
            waitTimeByQueue.put(q, new ArrayList<>());
            serviceTimeByQueue.put(q, new ArrayList<>());
            maxQueueLengths.put(q, 0);
            customersWaitedByQueue.put(q, 0);
        }
    }

    public void recordCustomerService(String queueName,
                                      double waitTime,
                                      double serviceTime) {

        waitTimeByQueue.computeIfAbsent(
                queueName, k -> new ArrayList<>()
        ).add(waitTime);

        serviceTimeByQueue.computeIfAbsent(
                queueName, k -> new ArrayList<>()
        ).add(serviceTime);

        // FIX: Count only customers whose waiting time was greater than zero.
        if (waitTime > 0) {
            customersWaitedByQueue.merge(queueName, 1, Integer::sum);
        }
    }

    // FIX: Record each generated inter-arrival time.
    public void recordInterArrivalTime(double interArrivalTime) {
        interArrivalTimes.add(interArrivalTime);
    }

    // FIX: Calculate the experimental average inter-arrival time.
    public double getAverageInterArrivalTime() {
        return interArrivalTimes.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    public int getInterArrivalObservationCount() {
        return interArrivalTimes.size();
    }

    public void updateMaxQueueLength(String queueName, int currentLength) {
        maxQueueLengths.put(
                queueName,
                Math.max(
                        maxQueueLengths.getOrDefault(queueName, 0),
                        currentLength
                )
        );
    }

    public void setTotalSimulationTime(double totalSimulationTime) {
        this.totalSimulationTime = totalSimulationTime;
    }

    public void setServers(List<BankServer> servers) {
        this.servers = servers;
    }

    public double getAverageWaitTime(String queueName) {

        List<Double> waits = waitTimeByQueue.getOrDefault(
                queueName, Collections.emptyList()
        );

        return waits.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    public double getMaxWaitTime(String queueName) {

        List<Double> waits = waitTimeByQueue.getOrDefault(
                queueName, Collections.emptyList()
        );

        return waits.stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0.0);
    }

    public double getAverageServiceTime(String queueName) {

        List<Double> services = serviceTimeByQueue.getOrDefault(
                queueName, Collections.emptyList()
        );

        return services.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    // FIX: Average service time for both teller queues combined.
    public double getAverageTellerServiceTime() {

        List<Double> tellerServices = new ArrayList<>();

        tellerServices.addAll(
                serviceTimeByQueue.getOrDefault(
                        "Drive-in Teller Queue", Collections.emptyList()
                )
        );

        tellerServices.addAll(
                serviceTimeByQueue.getOrDefault(
                        "Inside Teller Queue", Collections.emptyList()
                )
        );

        return tellerServices.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    // FIX: Average service time for Account Service customers.
    public double getAverageCustomerServiceTime() {
        return getAverageServiceTime("Customer Service Queue");
    }

    public int getTotalCustomerServed(String queueName) {

        return waitTimeByQueue.getOrDefault(
                queueName, Collections.emptyList()
        ).size();
    }

    public int getMaxQueueLength(String queueName) {
        return maxQueueLengths.getOrDefault(queueName, 0);
    }

    public int getCustomersWaited(String queueName) {
        return customersWaitedByQueue.getOrDefault(queueName, 0);
    }

    // FIX: Probability of waiting, expressed as a percentage.
    public double getProbabilityOfWaiting(String queueName) {

        int totalCustomers = getTotalCustomerServed(queueName);

        if (totalCustomers == 0) {
            return 0.0;
        }

        return (getCustomersWaited(queueName) /
                (double) totalCustomers) * 100.0;
    }

    public double getAverageServerUtilization(String queueName) {

        double sum = 0.0;
        int count = 0;

        for (BankServer server : servers) {

            if (server.getQueueType().equals(queueName)) {
                sum += server.getUtilization(totalSimulationTime);
                count++;
            }
        }

        return count == 0 ? 0.0 : sum / count;
    }

    // FIX: Average idle time for servers in a queue.
    public double getAverageServerIdleTime(String queueName) {

        double sum = 0.0;
        int count = 0;

        for (BankServer server : servers) {

            if (server.getQueueType().equals(queueName)) {
                sum += server.getTotalIdleTime(totalSimulationTime);
                count++;
            }
        }

        return count == 0 ? 0.0 : sum / count;
    }

    // FIX: Average idle percentage for servers in a queue.
    public double getAverageServerIdlePercentage(String queueName) {

        double sum = 0.0;
        int count = 0;

        for (BankServer server : servers) {

            if (server.getQueueType().equals(queueName)) {
                sum += server.getIdlePercentage(totalSimulationTime);
                count++;
            }
        }

        return count == 0 ? 0.0 : sum / count;
    }

    public double getOverallAverageWaitTime() {

        double total = 0.0;
        int count = 0;

        for (List<Double> list : waitTimeByQueue.values()) {
            for (double wait : list) {
                total += wait;
                count++;
            }
        }

        return count == 0 ? 0.0 : total / count;
    }

    public int getOverallCustomersServed() {

        return waitTimeByQueue.values()
                .stream()
                .mapToInt(List::size)
                .sum();
    }

    public List<BankServer> getServers() {
        return servers;
    }

    public double getTotalSimulationTime() {
        return totalSimulationTime;
    }

    public void printSummaryReport() {

        System.out.println("==============================================");
        System.out.println("      BANK QUEUE SIMULATION - PERFORMANCE REPORT");
        System.out.println("==============================================");

        System.out.printf(
                "Total Simulation Time : %.2f mins%n",
                totalSimulationTime
        );

        System.out.printf(
                "Total Customers Served: %d%n",
                getOverallCustomersServed()
        );

        System.out.printf(
                "Overall Avg Wait Time : %.2f mins%n",
                getOverallAverageWaitTime()
        );

        // FIX: Display experimental inter-arrival average.
        System.out.printf(
                "Experimental Avg Inter-arrival Time: %.2f mins%n",
                getAverageInterArrivalTime()
        );

        System.out.println("----------------------------------------------");

        String[] queues = {
                "Drive-in Teller Queue",
                "Inside Teller Queue",
                "Customer Service Queue"
        };

        for (String q : queues) {

            System.out.println("Queue: " + q);

            System.out.printf(
                    " - Customers Served       : %d%n",
                    getTotalCustomerServed(q)
            );

            System.out.printf(
                    " - Customers Waited       : %d%n",
                    getCustomersWaited(q)
            );

            System.out.printf(
                    " - Probability of Waiting : %.2f%%%n",
                    getProbabilityOfWaiting(q)
            );

            System.out.printf(
                    " - Avg Wait Time          : %.2f mins%n",
                    getAverageWaitTime(q)
            );

            System.out.printf(
                    " - Max Wait Time          : %.2f mins%n",
                    getMaxWaitTime(q)
            );

            System.out.printf(
                    " - Avg Service Time       : %.2f mins%n",
                    getAverageServiceTime(q)
            );

            System.out.printf(
                    " - Max Queue Length       : %d%n",
                    getMaxQueueLength(q)
            );

            System.out.printf(
                    " - Server Utilization     : %.2f%%%n",
                    getAverageServerUtilization(q)
            );

            System.out.printf(
                    " - Server Idle Time       : %.2f mins%n",
                    getAverageServerIdleTime(q)
            );

            System.out.printf(
                    " - Server Idle Percentage : %.2f%%%n",
                    getAverageServerIdlePercentage(q)
            );

            System.out.println("----------------------------------------------");
        }

        System.out.printf(
                "Average Teller Service Time: %.2f mins%n",
                getAverageTellerServiceTime()
        );

        System.out.printf(
                "Average Account Service Time: %.2f mins%n",
                getAverageCustomerServiceTime()
        );
    }
}
