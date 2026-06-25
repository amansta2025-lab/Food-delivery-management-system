/**
 * Represents an Order in the FoodChain system.
 */
public class Order {
    private int id;
    private String customerName;
    private double billAmount;
    private int time; // time in minutes (prep, delivery, or timestamp)
    private double profit; // profit from the order

    public Order(int id, String customerName, double billAmount, int time, double profit) {
        this.id = id;
        this.customerName = customerName;
        this.billAmount = billAmount;
        this.time = time;
        this.profit = profit;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public double getBillAmount() {
        return billAmount;
    }

    public void setBillAmount(double billAmount) {
        this.billAmount = billAmount;
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public double getProfit() {
        return profit;
    }

    public void setProfit(double profit) {
        this.profit = profit;
    }

    @Override
    public String toString() {
        return String.format("Order [ID: %d | Customer: %s | Bill: %.2f | Time: %d mins | Profit: %.2f]",
                id, customerName, billAmount, time, profit);
    }
}
