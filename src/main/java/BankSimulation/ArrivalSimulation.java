
package BankSimulation;

import java.util.ArrayList;
import java.util.List;

public class ArrivalSimulation {

    private final ArrivalGenerator arrivalGenerator;
    private final CustomerTypeGenerator typeGenerator;

    public ArrivalSimulation() {
        this.arrivalGenerator = new ArrivalGenerator();
        this.typeGenerator = new CustomerTypeGenerator();
    }

    public List<Customer> runSimulation(int numberOfCustomers) {

        // FIX: Validate the requested number of customers.
        if (numberOfCustomers < 0) {
            throw new IllegalArgumentException(
                    "Number of customers cannot be negative."
            );
        }

        List<Customer> customers = new ArrayList<>();
        double currentArrivalTime = 0.0;

        for (int i = 1; i <= numberOfCustomers; i++) {

            double interArrivalTime;
            double arrivalRandomNumber;

            if (i == 1) {
                // FIX: The first customer arrives at time zero.
                interArrivalTime = 0.0;
                arrivalRandomNumber = -1.0;

            } else {
                interArrivalTime =
                        arrivalGenerator.generateInterArrivalTime();

                arrivalRandomNumber =
                        arrivalGenerator.getLastRandomNumber();

                currentArrivalTime += interArrivalTime;
            }

            String customerType =
                    typeGenerator.generateCustomerType();

            double customerTypeRandomNumber =
                    typeGenerator.getLastRandomNumber();

            Customer customer = new Customer(
                    i,
                    arrivalRandomNumber,
                    customerTypeRandomNumber,
                    interArrivalTime,
                    currentArrivalTime,
                    customerType
            );

            // FIX: Generate arrival records only.
            // Actual queue routing belongs to BankServiceSimulation.
            customers.add(customer);
        }

        return customers;
    }
}
