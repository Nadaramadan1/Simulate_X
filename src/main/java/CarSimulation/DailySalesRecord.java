package CarSimulation;
public class DailySalesRecord {
    private final int day;
    private final double randomNumber;
    private final int demand;
    private final int beginningInventory;
    private final int beginningShowroom;
    private final int soldFromInventory;
    private final int soldFromShowroom;
    private final int totalSold;
    private final int shortage;
    private final int endingInventory;
    private final int endingShowroom;

    public DailySalesRecord(
            int day,
            double randomNumber,
            int demand,
            int beginningInventory,
            int beginningShowroom,
            int soldFromInventory,
            int soldFromShowroom,
            int totalSold,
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
        this.shortage = shortage;
        this.endingInventory = endingInventory;
        this.endingShowroom = endingShowroom;
    }

    public int getDay() { return day; }
    public double getRandomNumber() { return randomNumber; }
    public int getDemand() { return demand; }
    public int getBeginningInventory() { return beginningInventory; }
    public int getBeginningShowroom() { return beginningShowroom; }
    public int getSoldFromInventory() { return soldFromInventory; }
    public int getSoldFromShowroom() { return soldFromShowroom; }
    public int getTotalSold() { return totalSold; }
    public int getShortage() { return shortage; }
    public int getEndingInventory() { return endingInventory; }
    public int getEndingShowroom() { return endingShowroom; }
}
