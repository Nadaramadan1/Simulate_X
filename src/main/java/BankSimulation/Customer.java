
package BankSimulation;

public class Customer {

    private int customerId;
    private double arrivalRandomNumber;
    private double customerTypeRandomNumber;
    private double arrivalTime;
    private double interArrivalTime;
    private String customerType;
    private String assignedQueue;

    // Old constructor for compatibility
    public Customer(int customerId, double interArrivalTime,
                    double arrivalTime, String customerType) {

        this(customerId, -1, -1, interArrivalTime,
                arrivalTime, customerType);
    }

    // Previous constructor for compatibility
    public Customer(int customerId, double arrivalRandomNumber,
                    double interArrivalTime, double arrivalTime,
                    String customerType) {

        this(customerId, arrivalRandomNumber, -1,
                interArrivalTime, arrivalTime, customerType);
    }

    // New constructor
    public Customer(int customerId, double arrivalRandomNumber,
                    double customerTypeRandomNumber,
                    double interArrivalTime, double arrivalTime,
                    String customerType) {

        this.customerId = customerId;
        this.arrivalRandomNumber = arrivalRandomNumber;
        this.customerTypeRandomNumber = customerTypeRandomNumber;
        this.interArrivalTime = interArrivalTime;
        this.arrivalTime = arrivalTime;
        this.customerType = customerType;
        this.assignedQueue = "Not Assigned";
    }

    public int getCustomerId() {
        return customerId;
    }

    public double getArrivalRandomNumber() {
        return arrivalRandomNumber;
    }

    public double getCustomerTypeRandomNumber() {
        return customerTypeRandomNumber;
    }

    public double getArrivalTime() {
        return arrivalTime;
    }

    public double getInterArrivalTime() {
        return interArrivalTime;
    }

    public String getCustomerType() {
        return customerType;
    }

    public String getAssignedQueue() {
        return assignedQueue;
    }

    public void setAssignedQueue(String assignedQueue) {
        this.assignedQueue = assignedQueue;
    }
}
