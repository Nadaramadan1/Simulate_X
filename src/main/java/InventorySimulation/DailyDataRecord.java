package InventorySimulation;
// a record for the data of one day
public class DailyDataRecord {
    private final int day;
    private final double randomNumber;
    private final int demand;
    private final int beginningInventory;
    private final int beginningShowroom;
    private final int soldFromInventory;
    private final int soldFromShowroom;
    private final int totalSold;
    private final int sellingProfit;
    private final int holdingCost;
    private final int netProfit;
    private final int shortage;
    private final int endingInventory;
    private final int endingShowroom;

    public DailyDataRecord(
            int day,
            double randomNumber,
            int demand,
            int beginningInventory,
            int beginningShowroom,
            int soldFromInventory,
            int soldFromShowroom,
            int totalSold,
            int sellingProfit,
            int holdingCost,
            int netProfit,
            int shortage,
            int endingInventory,
            int endingShowroom) {
        this.day = day;
        this.randomNumber = randomNumber;
        this.demand = demand;
        this.beginningInventory = beginningInventory;
        this.beginningShowroom = beginningShowroom;
        this.soldFromInventory = soldFromInventory;
        this.soldFromShowroom = soldFromShowroom;
        this.totalSold = totalSold;
        this.sellingProfit = sellingProfit;
        this.holdingCost = holdingCost;
        this.netProfit = netProfit;
        this.shortage = shortage;
        this.endingInventory = endingInventory;
        this.endingShowroom = endingShowroom;
    }

    // getters
    public int getDay() { return day; }
    public int getDemand() { return demand; }
    public int getBeginningInventory() { return beginningInventory; }
    public int getBeginningShowroom() { return beginningShowroom; }
    public int getSoldFromInventory() { return soldFromInventory; }
    public int getSoldFromShowroom() { return soldFromShowroom; }
    public int getTotalSold() { return totalSold; }
    public int getSellingProfit() { return sellingProfit; }
    public int getHoldingCost() { return holdingCost; }
    public int getNetProfit() { return netProfit; }
    public int getShortage() { return shortage; }
    public int getEndingInventory() { return endingInventory; }
    public int getEndingShowroom() { return endingShowroom; }
}
