package InventorySimulation;

import java.util.ArrayList;
import java.util.List;

import static InventorySimulation.OneDaySimulator.MAX_INVENTORY_CAPACITY;
import static InventorySimulation.OneDaySimulator.MAX_SHOWROOM_CAPACITY;

public class CarDealerSimulator {
    private final OneDaySimulator manager;
    private final RandomGenerator demandGenerator;
    private final OrderManager orderManager;
    private final List<Integer> netProfitPerDay = new ArrayList<>();
    private final List<Integer> sellingProfitPerDay = new ArrayList<>();
    private final List<Integer> holdingCostPerDay = new ArrayList<>();
    private final List<Integer> arrivalsPerDay = new ArrayList<>();
    private final List<Order> ordersPerDay = new ArrayList<>();

    public CarDealerSimulator(OneDaySimulator m, RandomGenerator d, OrderManager o) {
        this.manager = m;
        this.demandGenerator = d;
        this.orderManager = o;

        orderManager.addInitialOrder(5, 2);
    }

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

    public void runSimulation(int NOdays) {
        for (int i = 1; i <= NOdays; i++) {
            runDay(i);
        }
    }

    public double getTotalNetProfit() {
        double totalNetProfit = 0;

        for (int i = 0; i < netProfitPerDay.size(); i++) {
            totalNetProfit += netProfitPerDay.get(i);
        }
        return totalNetProfit;
    }

    public double getTotalSellingProfit() {
        double totalSellingProfit = 0;

        for (int i = 0; i < sellingProfitPerDay.size(); i++) {
            totalSellingProfit += sellingProfitPerDay.get(i);
        }
        return totalSellingProfit;
    }

    public double getTotalHoldingCost() {
        double totalHoldingCost = 0;

        for (int i = 0; i < holdingCostPerDay.size(); i++) {
            totalHoldingCost += holdingCostPerDay.get(i);
        }
        return totalHoldingCost;
    }

    public double getAverageSellingProfit() {
        double avarageSellingProfit = 0;
        if (!sellingProfitPerDay.isEmpty()) { avarageSellingProfit = getTotalSellingProfit()/ netProfitPerDay.size(); }
        return avarageSellingProfit;
    }

    public double getAverageNetProfit() {
        double avarageNetProfit = 0;
        if (!netProfitPerDay.isEmpty()) { avarageNetProfit = getTotalNetProfit()/ netProfitPerDay.size(); }
        return avarageNetProfit;
    }

    public double getAverageHoldingCost() {
        double avarageHolding = 0;
        if (!holdingCostPerDay.isEmpty()) { avarageHolding = getTotalHoldingCost()/ holdingCostPerDay.size(); }
        return avarageHolding;
    }

    public double getAverageOrderingCost(int n) { return (getTotalSellingProfit() - (getTotalHoldingCost() + getTotalNetProfit())) / n; }

    public List<Integer> getNetProfitPerDay() { return new ArrayList<>(netProfitPerDay); }

    public List<Integer> getArrivalsPerDay() {
        return new ArrayList<> (arrivalsPerDay);
    }

    public List<Order> getOrdersPerDay() {
        return new ArrayList<> (ordersPerDay);
    }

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

    public double getAverageDemand() {
        List<DailyDataRecord> records = manager.getHistory();

        if (records.isEmpty()) return 0;

        double totalDemand = 0;

        for (DailyDataRecord record : records) {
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
