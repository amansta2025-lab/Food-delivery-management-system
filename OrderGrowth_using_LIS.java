import java.util.Scanner;

/**
 * Module 19: Order Growth using Longest Increasing Subsequence (LIS)
 * Manually implements LIS dynamic programming algorithm to analyze the longest period of
 * continuous month-over-month growth in order volumes.
 */
public class OrderGrowth_using_LIS {

    private static final int MAX_MONTHS = 24;
    private static int[] monthlyOrders = new int[MAX_MONTHS];
    private static int monthCount = 0;

    private static int[] lastComputedLis = null;

    /**
     * Menu-driven console runner for LIS module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("     MODULE 19: ORDER GROWTH ANALYSIS (LIS)");
            System.out.println("=============================================");
            System.out.println("1. Add Month's Order Count");
            System.out.println("2. Update Month's Order Count");
            System.out.println("3. Display Monthly Order Data");
            System.out.println("4. Find Longest Increasing Subsequence (LIS)");
            System.out.println("5. Display ASCII Growth Trend Chart");
            System.out.println("6. Load Demo Monthly Data (12 Months)");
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
                    addMonthMenu(scanner);
                    break;
                case 2:
                    updateMonthMenu(scanner);
                    break;
                case 3:
                    displayMonthlyData();
                    break;
                case 4:
                    computeLIS();
                    break;
                case 5:
                    displayAsciiChart();
                    break;
                case 6:
                    loadDemoData();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void addMonthMenu(Scanner scanner) {
        if (monthCount >= MAX_MONTHS) {
            System.out.println("Error: Maximum month log of " + MAX_MONTHS + " reached.");
            return;
        }
        System.out.print("Enter Order Count for Month " + (monthCount + 1) + ": ");
        try {
            int count = Integer.parseInt(scanner.nextLine().trim());
            if (count < 0) {
                System.out.println("Error: Order count cannot be negative.");
                return;
            }
            monthlyOrders[monthCount++] = count;
            lastComputedLis = null; // Invalidate LIS cache
            System.out.println("Month " + monthCount + " data recorded.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void updateMonthMenu(Scanner scanner) {
        System.out.print("Enter Month Number to Update (1 - " + monthCount + "): ");
        try {
            int mNum = Integer.parseInt(scanner.nextLine().trim());
            if (mNum < 1 || mNum > monthCount) {
                System.out.println("Error: Invalid month number.");
                return;
            }
            System.out.print("Enter New Order Count for Month " + mNum + ": ");
            int count = Integer.parseInt(scanner.nextLine().trim());
            if (count < 0) {
                System.out.println("Error: Order count cannot be negative.");
                return;
            }
            monthlyOrders[mNum - 1] = count;
            lastComputedLis = null; // Invalidate LIS cache
            System.out.println("Month " + mNum + " count updated to " + count);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void displayMonthlyData() {
        System.out.println("\n--- Monthly Order Logs ---");
        if (monthCount == 0) {
            System.out.println("No records found.");
            return;
        }
        for (int i = 0; i < monthCount; i++) {
            System.out.printf("  Month %02d : %d orders\n", (i + 1), monthlyOrders[i]);
        }
    }

    // --- LONGEST INCREASING SUBSEQUENCE (DP) ---

    private static void computeLIS() {
        if (monthCount == 0) {
            System.out.println("No monthly data recorded yet.");
            return;
        }

        int[] dp = new int[monthCount];
        int[] parent = new int[monthCount];

        for (int i = 0; i < monthCount; i++) {
            dp[i] = 1;
            parent[i] = -1;
        }

        for (int i = 1; i < monthCount; i++) {
            for (int j = 0; j < i; j++) {
                if (monthlyOrders[i] > monthlyOrders[j]) {
                    if (dp[j] + 1 > dp[i]) {
                        dp[i] = dp[j] + 1;
                        parent[i] = j;
                    }
                }
            }
        }

        // Find index of maximum length in dp
        int maxLen = 0;
        int maxIdx = 0;
        for (int i = 0; i < monthCount; i++) {
            if (dp[i] > maxLen) {
                maxLen = dp[i];
                maxIdx = i;
            }
        }

        // Traceback subsequence
        lastComputedLis = new int[maxLen];
        int curr = maxIdx;
        for (int i = maxLen - 1; i >= 0; i--) {
            lastComputedLis[i] = monthlyOrders[curr];
            curr = parent[curr];
        }

        System.out.println("\n--- LIS Computation Complete ---");
        System.out.println("Longest Period of Continuous Growth (LIS Length): " + maxLen + " months");
        System.out.print("Growth Subsequence Path: ");
        for (int i = 0; i < maxLen; i++) {
            System.out.print(lastComputedLis[i] + (i == maxLen - 1 ? "" : " -> "));
        }
        System.out.println();
    }

    private static void displayAsciiChart() {
        System.out.println("\n--- Monthly Order Growth Trend (ASCII Chart) ---");
        if (monthCount == 0) {
            System.out.println("No data available.");
            return;
        }

        // Scale factors: find max value to represent max width as 40 stars
        int maxVal = 1;
        for (int i = 0; i < monthCount; i++) {
            if (monthlyOrders[i] > maxVal) {
                maxVal = monthlyOrders[i];
            }
        }

        for (int i = 0; i < monthCount; i++) {
            int starsCount = (int) (((double) monthlyOrders[i] / maxVal) * 40);
            System.out.printf("  Month %02d [%4d] | ", (i + 1), monthlyOrders[i]);

            // Check if this monthly count is part of the last computed LIS
            boolean inLis = false;
            if (lastComputedLis != null) {
                for (int val : lastComputedLis) {
                    if (val == monthlyOrders[i]) {
                        inLis = true;
                        break;
                    }
                }
            }

            for (int s = 0; s < starsCount; s++) {
                System.out.print(inLis ? "#" : "*"); // # marks LIS peaks
            }
            System.out.println(inLis ? " [Peak Growth Point]" : "");
        }
        System.out.println("  *(Legend: '*' represent orders, '#' represent LIS growth progression nodes)*");
    }

    private static void loadDemoData() {
        monthCount = 0;
        lastComputedLis = null;

        // 12 Months of cyclical Indian food market growth
        int[] demoData = {120, 150, 110, 180, 200, 195, 250, 310, 280, 340, 390, 420};
        System.arraycopy(demoData, 0, monthlyOrders, 0, 12);
        monthCount = 12;

        System.out.println("Demo 12-month order stats loaded.");
        displayMonthlyData();
    }
}
