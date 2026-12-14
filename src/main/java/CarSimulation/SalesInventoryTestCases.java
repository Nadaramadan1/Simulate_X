package CarSimulation;

public class SalesInventoryTestCases {

    public static void main(String[] args) {
        testSellFromInventoryFirstThenShowroom();
        testShortageWhenBothEmptyOrInsufficient();
        testCapacityLimits();
        testCumulativeDistributionMapping();
        System.out.println("ALL PERSON 3 TEST CASES PASSED SUCCESSFULLY.");
    }

    // TC1: Verify selling from Inventory first, then Showroom
    private static void testSellFromInventoryFirstThenShowroom() {
        int[] demands = {0, 1, 2, 3, 4};
        double[] probs = {0.1, 0.2, 0.3, 0.25, 0.15};
        DemandGenerator gen = new DemandGenerator(demands, probs, 42L);

        // Initial: Inventory = 6, Showroom = 4, Demand = 8
        // Expected: 6 sold from Inventory (becomes 0), 2 sold from Showroom (becomes 2), Shortage = 0
        CarDealershipInventoryManager manager = new CarDealershipInventoryManager(6, 4);
        DailySalesRecord r1 = manager.processDayWithDemand(1, 0.50, 8);

        assert r1.getSoldFromInventory() == 6 : "Expected 6 sold from Inventory";
        assert r1.getSoldFromShowroom() == 2 : "Expected 2 sold from Showroom";
        assert r1.getTotalSold() == 8 : "Expected total sold = 8";
        assert r1.getShortage() == 0 : "Expected shortage = 0";
        assert r1.getEndingInventory() == 0 : "Expected ending Inventory = 0";
        assert r1.getEndingShowroom() == 2 : "Expected ending Showroom = 2";
    }

    // TC2: Verify shortage calculation when stock is insufficient or depleted
    private static void testShortageWhenBothEmptyOrInsufficient() {
        int[] demands = {0, 1, 2, 3};
        double[] probs = {0.25, 0.25, 0.25, 0.25};
        DemandGenerator gen = new DemandGenerator(demands, probs, 42L);

        // Initial: Inventory = 1, Showroom = 2, Demand = 5
        // Expected: 1 from Inventory + 2 from Showroom = 3 sold, Shortage = 2
        CarDealershipInventoryManager manager = new CarDealershipInventoryManager(1, 2);
        DailySalesRecord r1 = manager.processDayWithDemand(1, 0.10, 5);

        assert r1.getTotalSold() == 3 : "Expected total sold = 3";
        assert r1.getShortage() == 2 : "Expected shortage = 2";
        assert r1.getEndingInventory() == 0 : "Expected ending Inventory = 0";
        assert r1.getEndingShowroom() == 0 : "Expected ending Showroom = 0";

        // Next day with both at 0 and Demand = 3 -> Shortage = 3
        DailySalesRecord r2 = manager.processDayWithDemand(2, 0.20, 3);
        assert r2.getTotalSold() == 0 : "Expected total sold = 0";
        assert r2.getShortage() == 3 : "Expected shortage = 3";
    }

    // TC3: Verify maximum capacity bounds for Inventory (10) and Showroom (5)
    private static void testCapacityLimits() {
        boolean threwInventory = false;
        try {
            new CarDealershipInventoryManager(11, 2);
        } catch (IllegalArgumentException ex) {
            threwInventory = true;
        }
        assert threwInventory : "Expected exception for Inventory > 10";

        boolean threwShowroom = false;
        try {
            new CarDealershipInventoryManager(5, 6);
        } catch (IllegalArgumentException ex) {
            threwShowroom = true;
        }
        assert threwShowroom : "Expected exception for Showroom > 5";
    }

    // TC4: Verify cumulative probability interval mapping
    private static void testCumulativeDistributionMapping() {
        int[] demands = {1, 2, 3};
        double[] probs = {0.2, 0.5, 0.3}; // CDF: 0.2, 0.7, 1.0
        DemandGenerator gen = new DemandGenerator(demands, probs, 42L);

        assert gen.generateDemandFromRandom(0.19) == 1 : "Expected demand 1 for u=0.19";
        assert gen.generateDemandFromRandom(0.20) == 2 : "Expected demand 2 for u=0.20";
        assert gen.generateDemandFromRandom(0.69) == 2 : "Expected demand 2 for u=0.69";
        assert gen.generateDemandFromRandom(0.70) == 3 : "Expected demand 3 for u=0.70";
    }
}
