
package InventorySimulation;

import java.util.ArrayList;
import java.util.List;

public class OneDaySimulator {

    public static final int MAX_INVENTORY_CAPACITY = 10;
    public static final int MAX_SHOWROOM_CAPACITY = 5;
    public static final int CAR_SELLING_PROFIT = 10000;
    public static final int CAR_HOLDING_COST = 1000;

    private int inventory;
    private int showroom;
    private int totalShortage;
    private int totalSoldCars;
    private int totalDemand;
    private final List<DailyDataRecord> history = new ArrayList<>();

    public OneDaySimulator(int initialInventory, int initialShowroom) {
        setInventory(initialInventory);
        setShowroom(initialShowroom);
    }

    public void setInventory(int value) {
        if (value < 0 || value > MAX_INVENTORY_CAPACITY) {
            throw new IllegalArgumentException("Inventory must be between 0 and " + MAX_INVENTORY_CAPACITY);
        }
        this.inventory = value;
    }

    public void setShowroom(int value) {
        if (value < 0 || value > MAX_SHOWROOM_CAPACITY) {
            throw new IllegalArgumentException("Showroom must be between 0 and " + MAX_SHOWROOM_CAPACITY);
        }
        this.showroom = value;
    }

    // Processes a single day using a deterministic random variate u
    public DailyDataRecord processDayWithRandom(int day, RandomGenerator generator, double u) {
        int demand = generator.generateNumberFromRandom(u);
        return processDayWithDemand(day, u, demand);
    }

    // Processes a single day with an explicit demand value
    public DailyDataRecord processDayWithDemand(int day, double u, int demand) {
        if (demand < 0) {
            throw new IllegalArgumentException("Demand cannot be negative.");
        }

        int begInv = this.inventory;
        int begShow = this.showroom;

        // Sell from Inventory first up to its available stock
        int soldFromInv = Math.min(this.inventory, demand);
        this.inventory -= soldFromInv;

        int remainingDemand = demand - soldFromInv;

        // Sell remaining demand from Showroom after Inventory is depleted
        int soldFromShow = Math.min(this.showroom, remainingDemand);
        this.showroom -= soldFromShow;

        int totalSoldToday = soldFromInv + soldFromShow;
        int shortageToday = demand - totalSoldToday;
        int sellingProfitToday = (totalSoldToday * CAR_SELLING_PROFIT);
        int holdingCostToday = (getInventory() + getShowroom()) * CAR_HOLDING_COST;
        int netProfitToday = sellingProfitToday - holdingCostToday;


        this.totalDemand += demand;
        this.totalSoldCars += totalSoldToday;
        this.totalShortage += shortageToday;

        DailyDataRecord record = new DailyDataRecord(
                day,
                u,
                demand,
                begInv,
                begShow,
                soldFromInv,
                soldFromShow,
                totalSoldToday,
                sellingProfitToday,
                holdingCostToday,
                netProfitToday,
                shortageToday,
                this.inventory,
                this.showroom
        );

        history.add(record);
        return record;
    }

    public DailyDataRecord processDay(int day, RandomGenerator generator) {
        double u = generator.nextUniform();
        return processDayWithRandom(day, generator, u);
    }

    public int getInventory() {
        return inventory;
    }

    public int getShowroom() {
        return showroom;
    }

    public int getTotalShortage() {
        return totalShortage;
    }

    public int getTotalSoldCars() {
        return totalSoldCars;
    }

    public int getTotalDemand() {
        return totalDemand;
    }

    public List<DailyDataRecord> getHistory() {
        return new ArrayList<>(history);
    }
}
