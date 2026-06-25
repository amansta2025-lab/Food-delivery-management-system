import java.util.Scanner;

/**
 * Module 18: Profit Optimization using 0/1 Knapsack Dynamic Programming
 * Manually implements 0/1 Knapsack DP algorithm to select a subset of orders
 * that maximizes delivery profit under a total delivery time constraint.
 */
public class ProfitOptimization_using_KnapsackDP {

    private static final int MAX_ORDERS = 50;
    private static Order[] orders = new Order[MAX_ORDERS];
    private static int orderCount = 0;

    private static Order[] selectedOrders = null;
    private static int selectedCount = 0;
    private static double lastMaxProfit = 0.0;
    private static int lastTimeLimit = 0;

    /**
     * Menu-driven console runner for 0/1 Knapsack DP module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("   MODULE 18: HIGH PROFIT ORDERS (0/1 KNAPSACK)");
            System.out.println("=============================================");
            System.out.println("1. Add Order to Pool");
            System.out.println("2. Delete Order");
            System.out.println("3. Update Order Profit Value");
            System.out.println("4. Display Order Profit Pool");
            System.out.println("5. Optimize Profit (0/1 Knapsack DP)");
            System.out.println("6. Display Selected Orders from Last Run");
            System.out.println("7. Load Demo Orders");
            System.out.println("0. Return to Main Dashboard");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    addOrderMenu(scanner);
                    break;
                case 2:
                    deleteOrderMenu(scanner);
                    break;
                case 3:
                    updateProfitMenu(scanner);
                    break;
                case 4:
                    displayOrders("Available Orders for Profit Optimization", orders, orderCount);
                    break;
                case 5:
                    optimizeProfitMenu(scanner);
                    break;
                case 6:
                    showSelectedOrders();
                    break;
                case 7:
                    loadDemoData();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static int getOrderIndex(int id) {
        for (int i = 0; i < orderCount; i++) {
            if (orders[i] != null && orders[i].getId() == id) {
                return i;
            }
        }
        return -1;
    }

    private static void addOrderMenu(Scanner scanner) {
        if (orderCount >= MAX_ORDERS) {
            System.out.println("Error: Order pool is full.");
            return;
        }
        try {
            System.out.print("Enter Order ID: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (getOrderIndex(id) != -1) {
                System.out.println("Error: Order ID already exists.");
                return;
            }
            System.out.print("Enter Customer Name: ");
            String customerName = scanner.nextLine().trim();
            System.out.print("Enter Bill Amount: ");
            double bill = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter Transit Time (mins): ");
            int time = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter Estimated Profit (INR): ");
            double profit = Double.parseDouble(scanner.nextLine().trim());

            if (time <= 0 || profit <= 0) {
                System.out.println("Error: Time and profit must be positive numbers.");
                return;
            }

            orders[orderCount++] = new Order(id, customerName, bill, time, profit);
            selectedOrders = null; // Clear cache
            System.out.println("Order added to pool.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void deleteOrderMenu(Scanner scanner) {
        try {
            System.out.print("Enter Order ID to Delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            int idx = getOrderIndex(id);
            if (idx == -1) {
                System.out.println("Error: Order not found.");
                return;
            }

            // Shift elements
            for (int i = idx; i < orderCount - 1; i++) {
                orders[i] = orders[i + 1];
            }
            orders[orderCount - 1] = null;
            orderCount--;
            selectedOrders = null; // Clear cache
            System.out.println("Order deleted successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void updateProfitMenu(Scanner scanner) {
        try {
            System.out.print("Enter Order ID to Update Profit: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            int idx = getOrderIndex(id);
            if (idx == -1) {
                System.out.println("Error: Order not found.");
                return;
            }

            System.out.print("Enter New Profit (INR): ");
            double profit = Double.parseDouble(scanner.nextLine().trim());
            if (profit <= 0) {
                System.out.println("Error: Profit must be positive.");
                return;
            }

            orders[idx].setProfit(profit);
            selectedOrders = null; // Clear cache
            System.out.println("Order profit updated: " + orders[idx]);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void displayOrders(String title, Order[] array, int size) {
        System.out.println("\n--- " + title + " ---");
        if (size == 0) {
            System.out.println("No orders in pool.");
            return;
        }
        for (int i = 0; i < size; i++) {
            System.out.printf("  ID: %d | Customer: %-15s | Delivery Time: %d mins | Profit: INR %.2f\n",
                    array[i].getId(), array[i].getCustomerName(), array[i].getTime(), array[i].getProfit());
        }
    }

    // --- 0/1 KNAPSACK DP ALGORITHM ---

    private static void optimizeProfitMenu(Scanner scanner) {
        if (orderCount == 0) {
            System.out.println("No orders to optimize.");
            return;
        }
        System.out.print("Enter Maximum Delivery Time Limit (mins): ");
        int timeLimit;
        try {
            timeLimit = Integer.parseInt(scanner.nextLine().trim());
            if (timeLimit <= 0) {
                System.out.println("Error: Time limit must be positive.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid integer input.");
            return;
        }

        lastTimeLimit = timeLimit;

        // DP Table construction
        // dp[i][w] stores maximum profit with first i items and capacity w
        double[][] dp = new double[orderCount + 1][timeLimit + 1];

        for (int i = 1; i <= orderCount; i++) {
            int itemTime = orders[i - 1].getTime();
            double itemProfit = orders[i - 1].getProfit();
            for (int w = 0; w <= timeLimit; w++) {
                if (itemTime <= w) {
                    dp[i][w] = Math.max(dp[i - 1][w], dp[i - 1][w - itemTime] + itemProfit);
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }

        lastMaxProfit = dp[orderCount][timeLimit];

        // Traceback to reconstruct selected orders
        selectedOrders = new Order[orderCount];
        selectedCount = 0;

        int w = timeLimit;
        for (int i = orderCount; i > 0 && w > 0; i--) {
            // If value is different from row above, item was included
            if (dp[i][w] != dp[i - 1][w]) {
                selectedOrders[selectedCount++] = orders[i - 1];
                w -= orders[i - 1].getTime();
            }
        }

        System.out.printf("\nDP Matrix Optimization Complete.\nMaximized Profit: INR %.2f under limit of %d mins\n",
                lastMaxProfit, timeLimit);

        // Display matrix snippet (up to 7 items and 15 mins for presentation clarity)
        System.out.println("\n--- DP Table Snippet (Rows: Items, Cols: Time Mins) ---");
        int rPrint = Math.min(orderCount, 6);
        int cPrint = Math.min(timeLimit, 12);
        System.out.print("Item | ");
        for (int c = 0; c <= cPrint; c++) System.out.printf("%-5d", c);
        System.out.println("\n" + "-".repeat(10 + 5 * cPrint));
        for (int r = 0; r <= rPrint; r++) {
            System.out.printf("R%-3d | ", r);
            for (int c = 0; c <= cPrint; c++) {
                System.out.printf("%-5.0f", dp[r][c]);
            }
            System.out.println();
        }
        System.out.println("  *(Matrix printed up to first " + rPrint + " items and " + cPrint + " minutes)*");
    }

    private static void showSelectedOrders() {
        if (selectedOrders == null) {
            System.out.println("No optimization calculations found. Run 'Optimize Profit' first.");
            return;
        }
        System.out.printf("\n--- Loading High Profit Delivery Manifest (Max Duration: %d mins) ---\n", lastTimeLimit);
        int totalTime = 0;
        for (int i = 0; i < selectedCount; i++) {
            Order o = selectedOrders[i];
            totalTime += o.getTime();
            System.out.printf("  ID: %4d | Customer: %-15s | Time: %d mins | Profit: INR %.1f\n",
                    o.getId(), o.getCustomerName(), o.getTime(), o.getProfit());
        }
        System.out.println("-----------------------------------------------------------------");
        System.out.printf("Total Time Allocated: %d / %d mins | Maximized Profit: INR %.2f\n",
                totalTime, lastTimeLimit, lastMaxProfit);
    }

    private static void loadDemoData() {
        orderCount = 0;
        selectedOrders = null;

        // Load 6 orders with diverse time durations and profit points
        orders[orderCount++] = new Order(1801, "Amit Patel", 1200.0, 15, 300.0); // 15 mins / INR 300
        orders[orderCount++] = new Order(1802, "Rohan Verma", 1500.0, 25, 450.0); // 25 mins / INR 450
        orders[orderCount++] = new Order(1803, "Priya Sharma", 2200.0, 40, 600.0); // 40 mins / INR 600
        orders[orderCount++] = new Order(1804, "Kareena Sen", 950.0, 20, 350.0);  // 20 mins / INR 350
        orders[orderCount++] = new Order(1805, "Kabir Mehta", 1120.0, 30, 500.0);  // 30 mins / INR 500
        orders[orderCount++] = new Order(1806, "Neha Kakkar", 600.0, 10, 150.0);  // 10 mins / INR 150

        System.out.println("Demo profit-optimized orders loaded successfully.");
        displayOrders("Orders in Pool", orders, orderCount);
    }
}
