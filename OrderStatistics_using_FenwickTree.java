import java.util.Scanner;

/**
 * Module 6: Order Statistics using Fenwick Tree (Binary Indexed Tree)
 * Manually implements a Fenwick Tree to maintain order counts across 15 delivery zones.
 * Supports prefix sum queries, range sum queries, and dynamic updates in O(log N) time.
 */
public class OrderStatistics_using_FenwickTree {

    private static final int N = 15; // 15 Delivery Zones (1-indexed: 1 to 15)
    private static int[] bit = new int[N + 1];
    private static int[] baseArray = new int[N + 1];

    static {
        loadDemoData();
    }

    /**
     * Menu-driven console runner for Fenwick Tree module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("     MODULE 6: ORDER STATISTICS (FENWICK TREE)");
            System.out.println("=============================================");
            System.out.println("1. Build / Reset Tree");
            System.out.println("2. Update Order Count at Zone (Add/Set)");
            System.out.println("3. Prefix Sum Query (Zone 1 to K)");
            System.out.println("4. Range Sum Query (Zone L to R)");
            System.out.println("5. Display BIT Array & Base Counts");
            System.out.println("6. Load Demo Data");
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
                    buildTree();
                    System.out.println("Fenwick Tree rebuilt successfully from base array.");
                    break;
                case 2:
                    updateMenu(scanner);
                    break;
                case 3:
                    prefixSumMenu(scanner);
                    break;
                case 4:
                    rangeSumMenu(scanner);
                    break;
                case 5:
                    displayBIT();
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

    private static void updateMenu(Scanner scanner) {
        try {
            System.out.print("Enter Zone ID (1 - " + N + "): ");
            int zone = Integer.parseInt(scanner.nextLine().trim());
            if (zone < 1 || zone > N) {
                System.out.println("Error: Zone ID must be between 1 and " + N + ".");
                return;
            }
            System.out.println("Choose update mode:");
            System.out.println("  1. Add to existing count");
            System.out.println("  2. Set absolute count");
            System.out.print("Enter option (1 or 2): ");
            int mode = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter Order Count Value: ");
            int val = Integer.parseInt(scanner.nextLine().trim());

            if (mode == 1) {
                add(zone, val);
                baseArray[zone] += val;
                System.out.println("Added " + val + " orders to Zone " + zone);
            } else if (mode == 2) {
                int delta = val - baseArray[zone];
                add(zone, delta);
                baseArray[zone] = val;
                System.out.println("Set Zone " + zone + " orders to " + val);
            } else {
                System.out.println("Invalid option.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void prefixSumMenu(Scanner scanner) {
        try {
            System.out.print("Enter End Zone K (1 - " + N + "): ");
            int k = Integer.parseInt(scanner.nextLine().trim());
            if (k < 1 || k > N) {
                System.out.println("Error: Zone must be between 1 and " + N + ".");
                return;
            }

            int sum = query(k);
            System.out.println("Prefix Sum of Orders (Zone 1 to " + k + "): " + sum);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void rangeSumMenu(Scanner scanner) {
        try {
            System.out.print("Enter Start Zone L (1 - " + N + "): ");
            int L = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter End Zone R (1 - " + N + "): ");
            int R = Integer.parseInt(scanner.nextLine().trim());

            if (L < 1 || R > N || L > R) {
                System.out.println("Error: Invalid zone range.");
                return;
            }

            int sum = queryRange(L, R);
            System.out.println("Total Orders in Range [Zone " + L + " to Zone " + R + "]: " + sum);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void displayBIT() {
        System.out.println("\n--- Fenwick Tree (BIT) Status ---");
        System.out.printf("%-10s | %-12s | %-10s\n", "Zone ID", "Base Count", "BIT Array Val");
        System.out.println("----------------------------------------------");
        for (int i = 1; i <= N; i++) {
            System.out.printf("Zone %-5d | %-12d | %-10d\n", i, baseArray[i], bit[i]);
        }
    }

    // --- FENWICK TREE MANUAL ALGORITHM LOGIC ---

    private static void buildTree() {
        // Reset bit array
        for (int i = 1; i <= N; i++) {
            bit[i] = 0;
        }
        // Fill bit array from baseArray
        for (int i = 1; i <= N; i++) {
            add(i, baseArray[i]);
        }
    }

    private static void add(int index, int val) {
        while (index <= N) {
            bit[index] += val;
            index += index & (-index); // Get next node index: add last set bit
        }
    }

    private static int query(int index) {
        int sum = 0;
        while (index > 0) {
            sum += bit[index];
            index -= index & (-index); // Get parent node index: subtract last set bit
        }
        return sum;
    }

    private static int queryRange(int L, int R) {
        return query(R) - query(L - 1);
    }

    private static void loadDemoData() {
        // Sample order counts in different zones
        int[] demoCounts = {0, 10, 25, 5, 42, 17, 8, 30, 12, 60, 2, 15, 33, 9, 21, 14};
        System.arraycopy(demoCounts, 0, baseArray, 0, N + 1);
        buildTree();
        System.out.println("Demo order statistics counts loaded and Fenwick Tree initialized.");
    }
}
