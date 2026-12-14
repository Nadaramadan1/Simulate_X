
package CarSimulation;

import java.util.ArrayList;
import java.util.List;

public class CarDealerSimulator {

    private final CarDealershipInventoryManager manager;
    private final DemandGenerator demandGenerator;
    private final OrderManager orderManager;

    private final List<Integer> profitPerDay = new ArrayList<>();
    private final List<Integer> arrivalsPerDay = new ArrayList<>();
    private final List<Order> ordersPerDay = new ArrayList<>();

    private boolean simulationStarted = false;

    public CarDealerSimulator(CarDealershipInventoryManager m,
                              DemandGenerator d,
                              OrderManager o) {

        if (m == null || d == null || o == null) {
            throw new IllegalArgumentException("Simulation components cannot be null.");
        }

        this.manager = m;
        this.demandGenerator = d;
        this.orderManager = o;

        orderManager.addInitialOrder(5, 2);
    }

    public int receiveShipment(int day) {
        List<Order> shipment = orderManager.ordersArrivingToday(day);

        int carsArriving = 0;

        for (Order order : shipment) {
            carsArriving += order.getQuantity();
        }

        if (carsArriving > 0) {
            manager.receiveOrder(carsArriving);
        }

        return carsArriving;
    }

    public void runDay(int day) {
        if (day <= 0 || day != manager.getHistory().size() + 1) {
            throw new IllegalArgumentException("Days must run sequentially starting from day 1.");
        }

        simulationStarted = true;

        arrivalsPerDay.add(receiveShipment(day));

        DailySalesRecord record = manager.processDay(day, demandGenerator);

        // Daily revenue minus end-of-day holding cost.
        int dayProfit = (record.getTotalSold() * 10000)
                - ((record.getEndingInventory() + record.getEndingShowroom()) * 1000);

        Order order = null;

        if (orderManager.isReviewDay(day)) {
            int totalStock = manager.getInventory() + manager.getShowroom();
            order = orderManager.placeOrder(day, totalStock);

            if (order != null) {
                dayProfit -= 20000;
            }
        }

        ordersPerDay.add(order);
        profitPerDay.add(dayProfit);
    }

    public void runSimulation(int numberOfDays) {
        if (simulationStarted) {
            throw new IllegalStateException("Simulation has already started.");
        }

        if (numberOfDays <= 0) {
            throw new IllegalArgumentException("Number of days must be positive.");
        }

        for (int day = 1; day <= numberOfDays; day++) {
            runDay(day);
        }
    }

    public double getTotalNetProfit() {
        double totalProfit = 0;

        for (int profit : profitPerDay) {
            totalProfit += profit;
        }

        return totalProfit;
    }

    public double getAverageNetProfit() {
        if (profitPerDay.isEmpty()) {
            return 0;
        }

        return getTotalNetProfit() / profitPerDay.size();
    }

    public List<Integer> getProfitPerDay() {
        return new ArrayList<>(profitPerDay);
    }

    public List<Integer> getArrivalsPerDay() {
        return new ArrayList<>(arrivalsPerDay);
    }

    public List<Order> getOrdersPerDay() {
        return new ArrayList<>(ordersPerDay);
    }

    public double getAverageEndingInventory() {
        List<DailySalesRecord> records = manager.getHistory();

        if (records.isEmpty()) return 0;

        double total = 0;

        for (DailySalesRecord record : records) {
            total += record.getEndingInventory();
        }

        return total / records.size();
    }

    public double getAverageEndingShowroom() {
        List<DailySalesRecord> records = manager.getHistory();

        if (records.isEmpty()) return 0;

        double total = 0;

        for (DailySalesRecord record : records) {
            total += record.getEndingShowroom();
        }

        return total / records.size();
    }

    public int getShortageDays() {
        int totalShortageDays = 0;

        for (DailySalesRecord record : manager.getHistory()) {
            if (record.getShortage() > 0) {
                totalShortageDays++;
            }
        }

        return totalShortageDays;
    }

    public double getAverageDemand() {
        List<DailySalesRecord> records = manager.getHistory();

        if (records.isEmpty()) return 0;

        double totalDemand = 0;

        for (DailySalesRecord record : records) {
            totalDemand += record.getDemand();
        }

        return totalDemand / records.size();
    }

    public double getAverageLeadTime() {
        int totalLeadTime = 0;
        int numberOfOrders = 0;

        for (Order order : ordersPerDay) {
            if (order != null) {
                totalLeadTime += order.getLeadTime();
                numberOfOrders++;
            }
        }

        if (numberOfOrders == 0) return 0;

        return (double) totalLeadTime / numberOfOrders;
    }
}
