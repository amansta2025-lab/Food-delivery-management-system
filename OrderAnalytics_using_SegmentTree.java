import java.util.Scanner;

/**
 * Module 5: Order Analytics using Segment Tree
 * Manually implements a Segment Tree over hourly sales data (24-hour cycle).
 * Computes range sum, range max, and range min queries efficiently.
 */
public class OrderAnalytics_using_SegmentTree {

    private static class SegmentNode {
        int start, end;
        double sum;
        double max;
        double min;
        SegmentNode left, right;

        SegmentNode(int start, int end) {
            this.start = start;
            this.end = end;
            this.sum = 0;
            this.max = 0;
            this.min = 0;
            this.left = this.right = null;
        }
    }

    private static SegmentNode root = null;
    private static double[] hourlySales = new double[24]; // Base data (24 hours: 0 to 23)

    static {
        loadDemoData();
    }

    /**
     * Menu-driven console runner for Segment Tree module.
     */
    public static void run(Scanner scanner) {
        // Initialize base array with zeros
        for (int i = 0; i < 24; i++) {
            if (hourlySales[i] == 0) {
                hourlySales[i] = 0;
            }
        }

        // Build tree initially
        root = build(0, 23);

        while (true) {
            System.out.println("\n=============================================");
            System.out.println("     MODULE 5: ORDER ANALYTICS (SEGMENT TREE)");
            System.out.println("=============================================");
            System.out.println("1. Build / Reset Tree");
            System.out.println("2. Update Hourly Orders (Point Update)");
            System.out.println("3. Range Sum Query (Total Sales)");
            System.out.println("4. Range Maximum Query (Peak Sale Hour)");
            System.out.println("5. Range Minimum Query (Lowest Sale Hour)");
            System.out.println("6. Display Segment Tree Structure");
            System.out.println("7. Display Base Hourly Sales Array");
            System.out.println("8. Load Demo Data");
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
                    root = build(0, 23);
                    System.out.println("Segment Tree built/reset successfully.");
                    break;
                case 2:
                    updateMenu(scanner);
                    break;
                case 3:
                    rangeSumMenu(scanner);
                    break;
                case 4:
                    rangeMaxMenu(scanner);
                    break;
                case 5:
                    rangeMinMenu(scanner);
                    break;
                case 6:
                    System.out.println("\n--- Segment Tree Hierarchy ---");
                    display(root, 0);
                    break;
                case 7:
                    displayBaseArray();
                    break;
                case 8:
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
            System.out.print("Enter Hour (0 - 23): ");
            int hour = Integer.parseInt(scanner.nextLine().trim());
            if (hour < 0 || hour > 23) {
                System.out.println("Error: Hour must be between 0 and 23.");
                return;
            }
            System.out.print("Enter New Sales Amount (INR): ");
            double value = Double.parseDouble(scanner.nextLine().trim());

            hourlySales[hour] = value;
            update(root, hour, value);
            System.out.println("Updated hour " + hour + " with sales: INR " + value);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void rangeSumMenu(Scanner scanner) {
        try {
            System.out.print("Enter Start Hour (0 - 23): ");
            int start = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter End Hour (0 - 23): ");
            int end = Integer.parseInt(scanner.nextLine().trim());

            if (start < 0 || end > 23 || start > end) {
                System.out.println("Error: Invalid range indices.");
                return;
            }

            double totalSales = querySum(root, start, end);
            System.out.println("Total Sales in range [" + start + ", " + end + "]: INR " + totalSales);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void rangeMaxMenu(Scanner scanner) {
        try {
            System.out.print("Enter Start Hour (0 - 23): ");
            int start = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter End Hour (0 - 23): ");
            int end = Integer.parseInt(scanner.nextLine().trim());

            if (start < 0 || end > 23 || start > end) {
                System.out.println("Error: Invalid range indices.");
                return;
            }

            double maxSale = queryMax(root, start, end);
            System.out.println("Peak Sales value in range [" + start + ", " + end + "]: INR " + maxSale);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void rangeMinMenu(Scanner scanner) {
        try {
            System.out.print("Enter Start Hour (0 - 23): ");
            int start = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter End Hour (0 - 23): ");
            int end = Integer.parseInt(scanner.nextLine().trim());

            if (start < 0 || end > 23 || start > end) {
                System.out.println("Error: Invalid range indices.");
                return;
            }

            double minSale = queryMin(root, start, end);
            System.out.println("Lowest Sales value in range [" + start + ", " + end + "]: INR " + minSale);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void displayBaseArray() {
        System.out.println("\n--- Hourly Sales Array ---");
        for (int i = 0; i < 24; i++) {
            System.out.printf("Hour %02d:00 - %02d:59 => INR %.2f\n", i, i, hourlySales[i]);
        }
    }

    // --- SEGMENT TREE MANUAL ALGORITHM LOGIC ---

    private static SegmentNode build(int start, int end) {
        SegmentNode node = new SegmentNode(start, end);
        if (start == end) {
            node.sum = hourlySales[start];
            node.max = hourlySales[start];
            node.min = hourlySales[start];
            return node;
        }

        int mid = start + (end - start) / 2;
        node.left = build(start, mid);
        node.right = build(mid + 1, end);

        node.sum = node.left.sum + node.right.sum;
        node.max = Math.max(node.left.max, node.right.max);
        node.min = Math.min(node.left.min, node.right.min);

        return node;
    }

    private static void update(SegmentNode node, int index, double value) {
        if (node.start == node.end) {
            node.sum = value;
            node.max = value;
            node.min = value;
            return;
        }

        int mid = node.start + (node.end - node.start) / 2;
        if (index <= mid) {
            update(node.left, index, value);
        } else {
            update(node.right, index, value);
        }

        node.sum = node.left.sum + node.right.sum;
        node.max = Math.max(node.left.max, node.right.max);
        node.min = Math.min(node.left.min, node.right.min);
    }

    private static double querySum(SegmentNode node, int L, int R) {
        // Complete overlap
        if (node.start >= L && node.end <= R) {
            return node.sum;
        }
        // No overlap
        if (node.end < L || node.start > R) {
            return 0;
        }
        // Partial overlap
        return querySum(node.left, L, R) + querySum(node.right, L, R);
    }

    private static double queryMax(SegmentNode node, int L, int R) {
        // Complete overlap
        if (node.start >= L && node.end <= R) {
            return node.max;
        }
        // No overlap
        if (node.end < L || node.start > R) {
            return Double.NEGATIVE_INFINITY;
        }
        // Partial overlap
        return Math.max(queryMax(node.left, L, R), queryMax(node.right, L, R));
    }

    private static double queryMin(SegmentNode node, int L, int R) {
        // Complete overlap
        if (node.start >= L && node.end <= R) {
            return node.min;
        }
        // No overlap
        if (node.end < L || node.start > R) {
            return Double.POSITIVE_INFINITY;
        }
        // Partial overlap
        return Math.min(queryMin(node.left, L, R), queryMin(node.right, L, R));
    }

    private static void display(SegmentNode node, int indent) {
        if (node == null) return;
        for (int i = 0; i < indent; i++) System.out.print("  ");
        System.out.printf("[%d - %d] Sum: %.2f | Max: %.2f | Min: %.2f\n",
                node.start, node.end, node.sum, node.max, node.min);
        display(node.left, indent + 2);
        display(node.right, indent + 2);
    }

    private static void loadDemoData() {
        // Mock a standard day with peaks:
        // Afternoon lunch: hours 12-14
        // Evening dinner: hours 19-22
        // Middle of night: hours 2-5 are very low
        double[] demoData = {
            1500, 800,  300,  100,  0,    150,
            600,  1200, 2200, 1800, 1500, 2800,
            5500, 4800, 2000, 1700, 2200, 3100,
            6200, 8500, 9200, 5000, 3000, 2100
        };
        System.arraycopy(demoData, 0, hourlySales, 0, 24);
        root = build(0, 23);
        System.out.println("Demo hourly sales loaded and Segment Tree built.");
    }
}
