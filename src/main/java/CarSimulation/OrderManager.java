
package CarSimulation;

import java.util.ArrayList;
import java.util.List;

public class OrderManager {

    private static final int TOTAL_CAPACITY =
            CarDealershipInventoryManager.MAX_INVENTORY_CAPACITY
                    + CarDealershipInventoryManager.MAX_SHOWROOM_CAPACITY;

    private final int N;
    private final LeadTimeGenerator leadTimeGenerator;

    private final List<Order> placedOrders = new ArrayList<>();

    private int ordersMade = 0;
    private boolean initialOrderAdded = false;

    public OrderManager(int N, LeadTimeGenerator generator) {

        if (N <= 0) {
            throw new IllegalArgumentException("Review period must be at least 1.");
        }

        if (generator == null) {
            throw new IllegalArgumentException("Lead time generator cannot be null.");
        }

        this.N = N;
        this.leadTimeGenerator = generator;
    }

    public boolean isReviewDay(int day) {
        return day > 0 && day % N == 0;
    }

    public void addInitialOrder(int quantity, int arrivalDay) {

        if (initialOrderAdded) {
            throw new IllegalStateException("Initial order has already been added.");
        }

        if (quantity <= 0 || arrivalDay <= 0 || quantity > TOTAL_CAPACITY) {
            throw new IllegalArgumentException("Invalid initial order.");
        }

        Order initialOrder = new Order(quantity, 0, arrivalDay, arrivalDay);

        placedOrders.add(initialOrder);
        initialOrderAdded = true;
    }

    public Order placeOrder(int orderDay, int currentStock) {

        if (orderDay <= 0 || currentStock < 0 || currentStock > TOTAL_CAPACITY) {
            throw new IllegalArgumentException("Invalid order day or current stock.");
        }

        int pendingQuantity = getPendingOrderQuantity();

        int quantity = TOTAL_CAPACITY - currentStock - pendingQuantity;

        if (quantity <= 0) {
            return null;
        }

        int leadTime = leadTimeGenerator.nextLeadTime();
        int arrivalDay = orderDay + leadTime;

        Order order = new Order(quantity, orderDay, arrivalDay, leadTime);

        placedOrders.add(order);
        ordersMade++;

        return order;
    }

    public ArrayList<Order> ordersArrivingToday(int day) {

        if (day < 0) {
            throw new IllegalArgumentException("Day cannot be negative.");
        }

        ArrayList<Order> arrivingOrders = new ArrayList<>();

        for (Order order : placedOrders) {
            if (order.getArrivalDay() == day) {
                arrivingOrders.add(order);
            }
        }

        placedOrders.removeAll(arrivingOrders);

        return arrivingOrders;
    }

    public int getPendingOrderQuantity() {

        int total = 0;

        for (Order order : placedOrders) {
            total += order.getQuantity();
        }

        return total;
    }

    public List<Order> getPlacedOrders() {
        return new ArrayList<>(placedOrders);
    }

    public int getOrdersMade() {
        return ordersMade;
    }

    public int getReviewPeriod() {
        return N;
    }
}
