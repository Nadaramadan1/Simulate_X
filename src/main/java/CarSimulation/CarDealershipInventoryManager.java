
package CarSimulation;

import java.util.ArrayList;
import java.util.List;

public class CarDealershipInventoryManager {

    public static final int MAX_INVENTORY_CAPACITY = 10;
    public static final int MAX_SHOWROOM_CAPACITY = 5;

    private int inventory;
    private int showroom;
    private int totalShortage;
    private int totalSoldCars;
    private int totalDemand;

    private final List<DailySalesRecord> history = new ArrayList<>();

    public CarDealershipInventoryManager(int initialInventory, int initialShowroom) {
        setInventory(initialInventory);
        setShowroom(initialShowroom);
    }

    public void setInventory(int value) {
        if (value < 0 || value > MAX_INVENTORY_CAPACITY) {
            throw new IllegalArgumentException("Invalid inventory quantity.");
        }
        inventory = value;
    }

    public void setShowroom(int value) {
        if (value < 0 || value > MAX_SHOWROOM_CAPACITY) {
            throw new IllegalArgumentException("Invalid showroom quantity.");
        }
        showroom = value;
    }

    // FIX: Receive shipment by filling showroom first, then inventory.
    public void receiveOrder(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Order quantity cannot be negative.");
        }

        int availableCapacity =
                (MAX_SHOWROOM_CAPACITY - showroom)
                        + (MAX_INVENTORY_CAPACITY - inventory);

        if (quantity > availableCapacity) {
            throw new IllegalArgumentException("Shipment exceeds total capacity.");
        }

        int toShowroom = Math.min(quantity, MAX_SHOWROOM_CAPACITY - showroom);
        int remaining = quantity - toShowroom;
        int toInventory = Math.min(remaining, MAX_INVENTORY_CAPACITY - inventory);

        showroom += toShowroom;
        inventory += toInventory;
    }

    public DailySalesRecord processDayWithRandom(int day, DemandGenerator generator, double u) {
        int demand = generator.generateDemandFromRandom(u);
        return processDayWithDemand(day, u, demand);
    }

    public DailySalesRecord processDayWithDemand(int day, double u, int demand) {
        if (day <= 0 || !Double.isFinite(u) || u < 0 || u >= 1 || demand < 0) {
            throw new IllegalArgumentException("Invalid daily simulation input.");
        }

        int beginningInventory = inventory;
        int beginningShowroom = showroom;

        int remainingDemand = demand;

        int soldFromInventory = Math.min(inventory, remainingDemand);
        inventory -= soldFromInventory;
        remainingDemand -= soldFromInventory;

        int soldFromShowroom = Math.min(showroom, remainingDemand);
        showroom -= soldFromShowroom;
        remainingDemand -= soldFromShowroom;

        int totalSold = soldFromInventory + soldFromShowroom;
        int shortage = remainingDemand;

        totalDemand += demand;
        totalSoldCars += totalSold;
        totalShortage += shortage;

        DailySalesRecord record = new DailySalesRecord(
                day,
                u,
                demand,
                beginningInventory,
                beginningShowroom,
                soldFromInventory,
                soldFromShowroom,
                totalSold,
                shortage,
                inventory,
                showroom
        );

        history.add(record);
        return record;
    }

    public DailySalesRecord processDay(int day, DemandGenerator generator) {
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

    public List<DailySalesRecord> getHistory() {
        return new ArrayList<>(history);
    }
}
