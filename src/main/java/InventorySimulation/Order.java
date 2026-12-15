
package InventorySimulation;

public class Order {

    private final int quantity;
    private final int orderDay;
    private final int arrivalDay;
    private final int leadTime;

    public Order(int quantity, int orderDay, int arrivalDay, int leadTime) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Order quantity must be positive."
            );
        }

        if (orderDay < 0 || leadTime <= 0 ||
                arrivalDay != orderDay + leadTime + 1 ) {
            throw new IllegalArgumentException(
                    "Invalid order dates or lead time."
            );
        }

        this.quantity = quantity;
        this.orderDay = orderDay;
        this.arrivalDay = arrivalDay;
        this.leadTime = leadTime;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getOrderDay() {
        return orderDay;
    }

    public int getArrivalDay() {
        return arrivalDay;
    }

    public int getLeadTime() {
        return leadTime;
    }
}
