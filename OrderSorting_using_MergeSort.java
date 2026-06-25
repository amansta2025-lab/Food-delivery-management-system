import java.util.Scanner;

/**
 * Module 12: Order Sorting using Merge Sort
 * Manually implements Merge Sort to sort food orders by preparation/delivery time.
 */
public class OrderSorting_using_MergeSort {

    private static final int MAX_ORDERS = 100;
    private static Order[] orders = new Order[MAX_ORDERS];
    private static int orderCount = 0;

    private static Order[] sortedOrders = null;

    /**
     * Menu-driven console runner for Merge Sort module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("   MODULE 12: SORT ORDERS BY TIME (MERGE SORT)");
            System.out.println("=============================================");
            System.out.println("1. Add Order");
            System.out.println("2. Delete Order");
            System.out.println("3. Update Order Time");
            System.out.println("4. Display Unsorted Orders");
            System.out.println("5. Perform Merge Sort");
            System.out.println("6. Display Sorted Orders");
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
                    updateOrderTimeMenu(scanner);
                    break;
                case 4:
                    displayOrders("Unsorted Orders (Original Input Sequence)", orders, orderCount);
                    break;
                case 5:
                    runMergeSort();
                    break;
                case 6:
                    if (sortedOrders == null) {
                        System.out.println("Please run 'Perform Merge Sort' first.");
                    } else {
                        displayOrders("Sorted Orders (Ascending by Time)", sortedOrders, orderCount);
                    }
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

    private static void addOrderMenu(Scanner scanner) {
        if (orderCount >= MAX_ORDERS) {
            System.out.println("Error: Maximum orders storage reached.");
            return;
        }
        try {
            System.out.print("Enter Order ID: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            // Check duplicate
            for (int i = 0; i < orderCount; i++) {
                if (orders[i].getId() == id) {
                    System.out.println("Error: Order with ID " + id + " already exists.");
                    return;
                }
            }

            System.out.print("Enter Customer Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter Bill Amount: ");
            double bill = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter Prep/Delivery Time (mins): ");
            int time = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter Order Profit: ");
            double profit = Double.parseDouble(scanner.nextLine().trim());

            orders[orderCount++] = new Order(id, name, bill, time, profit);
            sortedOrders = null; // Invalidate sorted cache
            System.out.println("Order added successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void deleteOrderMenu(Scanner scanner) {
        try {
            System.out.print("Enter Order ID to Delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            int idx = -1;
            for (int i = 0; i < orderCount; i++) {
                if (orders[i].getId() == id) {
                    idx = i;
                    break;
                }
            }

            if (idx == -1) {
                System.out.println("Error: Order with ID " + id + " not found.");
                return;
            }

            // Shift elements
            for (int i = idx; i < orderCount - 1; i++) {
                orders[i] = orders[i + 1];
            }
            orders[orderCount - 1] = null;
            orderCount--;
            sortedOrders = null; // Invalidate sorted cache
            System.out.println("Order deleted successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void updateOrderTimeMenu(Scanner scanner) {
        try {
            System.out.print("Enter Order ID to Update Time: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            Order found = null;
            for (int i = 0; i < orderCount; i++) {
                if (orders[i].getId() == id) {
                    found = orders[i];
                    break;
                }
            }

            if (found == null) {
                System.out.println("Error: Order not found.");
                return;
            }

            System.out.print("Enter New Prep/Delivery Time (mins): ");
            int time = Integer.parseInt(scanner.nextLine().trim());
            found.setTime(time);
            sortedOrders = null; // Invalidate sorted cache
            System.out.println("Order time updated: " + found);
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
            System.out.printf("  %02d. %s\n", (i + 1), array[i]);
        }
    }

    // --- MERGE SORT ALGORITHM ---

    private static void runMergeSort() {
        if (orderCount == 0) {
            System.out.println("No orders to sort.");
            return;
        }

        // Initialize/Copy to sorted array
        sortedOrders = new Order[orderCount];
        System.arraycopy(orders, 0, sortedOrders, 0, orderCount);

        mergeSort(sortedOrders, 0, orderCount - 1);
        System.out.println("Merge Sort completed. Orders sorted by Time (Ascending).");
    }

    private static void mergeSort(Order[] arr, int left, int right) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(arr, left, mid);
            mergeSort(arr, mid + 1, right);
            merge(arr, left, mid, right);
        }
    }

    private static void merge(Order[] arr, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        Order[] L = new Order[n1];
        Order[] R = new Order[n2];

        for (int i = 0; i < n1; ++i) {
            L[i] = arr[left + i];
        }
        for (int j = 0; j < n2; ++j) {
            R[j] = arr[mid + 1 + j];
        }

        int i = 0, j = 0;
        int k = left;
        while (i < n1 && j < n2) {
            if (L[i].getTime() <= R[j].getTime()) {
                arr[k] = L[i];
                i++;
            } else {
                arr[k] = R[j];
                j++;
            }
            k++;
        }

        while (i < n1) {
            arr[k] = L[i];
            i++;
            k++;
        }

        while (j < n2) {
            arr[k] = R[j];
            j++;
            k++;
        }
    }

    private static void loadDemoData() {
        orderCount = 0;
        sortedOrders = null;

        orders[orderCount++] = new Order(1201, "Aishwarya Sen", 1450.0, 30, 290);
        orders[orderCount++] = new Order(1202, "Vikram Malhotra", 680.0, 15, 110);
        orders[orderCount++] = new Order(1203, "Rajesh Khanna", 2200.0, 45, 450);
        orders[orderCount++] = new Order(1204, "Kareena Kapoor", 950.0, 20, 180);
        orders[orderCount++] = new Order(1205, "Pooja Hegde", 1120.0, 10, 220);
        orders[orderCount++] = new Order(1206, "Suresh Raina", 450.0, 25, 70);
        orders[orderCount++] = new Order(1207, "Hardik Pandya", 1850.0, 35, 370);

        System.out.println("Demo orders loaded successfully.");
        displayOrders("Unsorted Orders (Original Input Sequence)", orders, orderCount);
    }
}
