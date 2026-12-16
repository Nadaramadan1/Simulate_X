package InventorySimulation;

import java.util.ArrayList;
import java.util.List;

import static InventorySimulation.OneDaySimulator.MAX_INVENTORY_CAPACITY;
import static InventorySimulation.OneDaySimulator.MAX_SHOWROOM_CAPACITY;

// The main class that runs the full simulation
public class CarDealerSimulator {
    private final OneDaySimulator manager;
    private final RandomGenerator demandGenerator;
    private final OrderManager orderManager;
    private final List<Integer> netProfitPerDay = new ArrayList<>();
    private final List<Integer> sellingProfitPerDay = new ArrayList<>();
    private final List<Integer> holdingCostPerDay = new ArrayList<>();
    private final List<Integer> arrivalsPerDay = new ArrayList<>();
    private final List<Order> ordersPerDay = new ArrayList<>();


    // constructor
    public CarDealerSimulator(OneDaySimulator m, RandomGenerator d, OrderManager o) {
        this.manager = m;
        this.demandGenerator = d;
        this.orderManager = o;

        orderManager.addInitialOrder(5, 2);
    }

    // recieving the shipment (if there is one that day) first thing in the day
    public int receiveShipment(int day) {
        int carsArriving = 0;
        List<Order> shipment = orderManager.ordersArrivingToday(day);
        for (int i = 0; i < shipment.size(); i++) {
            carsArriving += shipment.get(i).getQuantity();
        }

        int showroomSpace = MAX_SHOWROOM_CAPACITY - manager.getShowroom();
        int toShowroom = Math.min(showroomSpace, carsArriving);

        int inventorySpace = MAX_INVENTORY_CAPACITY - manager.getInventory();
        int toInventory = Math.min(inventorySpace, (carsArriving - toShowroom));

        manager.setShowroom(manager.getShowroom() + toShowroom);
        manager.setInventory(manager.getInventory() + toInventory);

        return carsArriving;

    }

    // running the day using the one day simulator to process the selling
    // and the order manager to handel orders if its order day
    // subtracts the ordering cost from the net profit if there is an order made
    public void runDay(int day) {
        arrivalsPerDay.add(receiveShipment(day));
        DailyDataRecord record = manager.processDay(day, demandGenerator);
        int dayNetProfit = record.getNetProfit();
        Order order = null;

        if (orderManager.isReviewDay(day)) {
            int totalStock = manager.getInventory() + manager.getShowroom();
            order = orderManager.placeOrder(day, totalStock);
            if (order != null) {
                dayNetProfit -= 20000;
            }
        }
        ordersPerDay.add(order);
        netProfitPerDay.add(dayNetProfit);
        sellingProfitPerDay.add(record.getSellingProfit());
        holdingCostPerDay.add(record.getHoldingCost());
    }

    // running the simulation for the spesified NO days
    public void runSimulation(int NOdays) {
        for (int i = 1; i <= NOdays; i++) {
            runDay(i);
        }
    }

    // calculate the total selleng profit
    public double getTotalSellingProfit() {
        double totalSellingProfit = 0;

        for (int i = 0; i < sellingProfitPerDay.size(); i++) {
            totalSellingProfit += sellingProfitPerDay.get(i);
        }
        return totalSellingProfit;
    }

    // calculate the total holding cost
    public double getTotalHoldingCost() {
        double totalHoldingCost = 0;

        for (int i = 0; i < holdingCostPerDay.size(); i++) {
            totalHoldingCost += holdingCostPerDay.get(i);
        }
        return totalHoldingCost;
    }

    // calculate the total net profit
    public double getTotalNetProfit() {
        double totalNetProfit = 0;

        for (int i = 0; i < netProfitPerDay.size(); i++) {
            totalNetProfit += netProfitPerDay.get(i);
        }
        return totalNetProfit;
    }

    // calculate the average selling profit
    public double getAverageSellingProfit() {
        double avarageSellingProfit = 0;
        if (!sellingProfitPerDay.isEmpty()) { avarageSellingProfit = getTotalSellingProfit()/ netProfitPerDay.size(); }
        return avarageSellingProfit;
    }

    // calculate the average holding cost
    public double getAverageHoldingCost() {
        double avarageHolding = 0;
        if (!holdingCostPerDay.isEmpty()) { avarageHolding = getTotalHoldingCost()/ holdingCostPerDay.size(); }
        return avarageHolding;
    }

    // calculate the average net profit
    public double getAverageNetProfit() {
        double avarageNetProfit = 0;
        if (!netProfitPerDay.isEmpty()) { avarageNetProfit = getTotalNetProfit()/ netProfitPerDay.size(); }
        return avarageNetProfit;
    }

    // calculate the average ending inv
    public double getAverageEndingInventory() {
        double totalEndidngInv = 0;
        List<DailyDataRecord> dailySalesRecords= manager.getHistory();
        if (dailySalesRecords.size() <= 0) {
            return 0;
        }
        else {
            for (int i = 0; i < dailySalesRecords.size(); i++) {
                totalEndidngInv += dailySalesRecords.get(i).getEndingInventory();
            }

            return totalEndidngInv / dailySalesRecords.size();
        }
    }

    // calculate the average ending showroom
    public double getAverageEndingShowroom() {
        double totalEndidngSh = 0;
        List<DailyDataRecord> dailySalesRecords= manager.getHistory();
        if (dailySalesRecords.size() <= 0) {
            return 0;
        }
        else {
            for (int i = 0; i < dailySalesRecords.size(); i++) {
                totalEndidngSh += dailySalesRecords.get(i).getEndingShowroom();
            }

            return totalEndidngSh / dailySalesRecords.size();
        }
    }

    // calculate the total shortage days
    public int getShortageDays() {
        int totalShortageDays = 0;
        List<DailyDataRecord> dailySalesRecords= manager.getHistory();
        for (int i = 0; i < dailySalesRecords.size(); i++) {
            if (dailySalesRecords.get(i).getShortage() > 0) {
                totalShortageDays++;
            }
        }
        return totalShortageDays;
    }

    // calculate the average demand
    public double getAverageDemand() {
        List<DailyDataRecord> records = manager.getHistory();

        if (records.isEmpty()) return 0;
        double totalDemand = 0;

        for (DailyDataRecord record : records) {
            totalDemand += record.getDemand();
        }

        return totalDemand / records.size();
    }

    // calculate the average lead time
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

    // for gui
    public List<Integer> getNetProfitPerDay() { return new ArrayList<>(netProfitPerDay); }

    public List<Integer> getArrivalsPerDay() {
        return new ArrayList<> (arrivalsPerDay);
    }

    public List<Order> getOrdersPerDay() {
        return new ArrayList<> (ordersPerDay);
    }

    public double getAverageOrderingCost(int n) { return (getTotalSellingProfit() - (getTotalHoldingCost() + getTotalNetProfit())) / n; }

}
