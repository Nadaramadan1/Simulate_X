
package InventorySimulation;

import java.util.ArrayList;
import java.util.List;
// ordering manager
public class OrderManager {

    private final int N;
    private final RandomGenerator leadTimeGenerator;
    private final List<Order> placedOrders = new ArrayList<>();
    private int ordersMade = 0;

    public OrderManager(int N, RandomGenerator LTgenerator) {

        if (N <= 0) {
            throw new IllegalArgumentException("Review period must be at least 1.");
        }

        if (LTgenerator == null) {
            throw new IllegalArgumentException("Lead time generator cannot be null.");
        }

        this.N = N;
        this.leadTimeGenerator = LTgenerator;
    }

    // adds the initial order specified in the problem
    public void addInitialOrder(int quantity, int arrivalDay) {
        int orderDay = 0;
        int leadTime = arrivalDay;

        Order order = new Order(quantity, orderDay, arrivalDay + 1, leadTime);
        placedOrders.add(order);
    }

    // checks if its order day
    public boolean isReviewDay(int day) {
        return day > 0 && day % N == 0;
    }

    //places an order if it is review day
    public Order placeOrder(int orderDay, int currentStock) {
        Order order;
        int placedOrdersQuantity = 0;
        for (int i = 0; i < placedOrders.size(); i++) {
            placedOrdersQuantity += placedOrders.get(i).getQuantity();
        }

        int quantity = 15 - (currentStock + placedOrdersQuantity);
        if (quantity <= 0) return null;
        else {
            int leadTime = leadTimeGenerator.nextRandom();
            int arrivalDay = orderDay + leadTime;
            order = new Order(quantity, orderDay, arrivalDay + 1, leadTime);
            placedOrders.add(order);
            ordersMade++;
        }
        return order;
    }

    // returns orders arriving in a day
    public ArrayList<Order> ordersArrivingToday(int day) {

        if (day < 0) {
            throw new IllegalArgumentException("Day cannot be negative.");
        }

        ArrayList<Order> arrivingOrders = new ArrayList<Order>();
        for (int i = 0; i < placedOrders.size(); i++) {
            if (placedOrders.get(i).getArrivalDay() == day) {
                arrivingOrders.add(placedOrders.get(i));
            }
        }
        placedOrders.removeAll(arrivingOrders);
        return arrivingOrders;
    }

}
