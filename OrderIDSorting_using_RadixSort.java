import java.util.Scanner;

/**
 * Module 15: Order ID Sorting using Radix Sort
 * Manually implements Radix Sort to sort integer Order IDs.
 * Uses Counting Sort as a stable sort subroutine for each digit place.
 */
public class OrderIDSorting_using_RadixSort {

    private static final int MAX_IDS = 100;
    private static int[] orderIds = new int[MAX_IDS];
    private static int idCount = 0;

    private static int[] sortedIds = null;

    /**
     * Menu-driven console runner for Radix Sort module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("     MODULE 15: ORDER ID SORTING (RADIX SORT)");
            System.out.println("=============================================");
            System.out.println("1. Insert Order ID");
            System.out.println("2. Delete Order ID");
            System.out.println("3. Display Order IDs");
            System.out.println("4. Perform Radix Sort");
            System.out.println("5. Display Sorted Order IDs");
            System.out.println("6. Load Demo Order IDs");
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
                    insertIdMenu(scanner);
                    break;
                case 2:
                    deleteIdMenu(scanner);
                    break;
                case 3:
                    displayIds("Current Order IDs (Original Sequence)", orderIds, idCount);
                    break;
                case 4:
                    runRadixSort();
                    break;
                case 5:
                    if (sortedIds == null) {
                        System.out.println("Please run 'Perform Radix Sort' first.");
                    } else {
                        displayIds("Sorted Order IDs", sortedIds, idCount);
                    }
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

    private static void insertIdMenu(Scanner scanner) {
        if (idCount >= MAX_IDS) {
            System.out.println("Error: ID storage limit reached.");
            return;
        }
        System.out.print("Enter Integer Order ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (id < 0) {
                System.out.println("Error: Order ID must be positive.");
                return;
            }
            // Check duplicate
            for (int i = 0; i < idCount; i++) {
                if (orderIds[i] == id) {
                    System.out.println("Error: Order ID " + id + " already exists.");
                    return;
                }
            }
            orderIds[idCount++] = id;
            sortedIds = null; // Invalidate sorted cache
            System.out.println("Order ID inserted.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid integer input.");
        }
    }

    private static void deleteIdMenu(Scanner scanner) {
        System.out.print("Enter Order ID to Delete: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            int idx = -1;
            for (int i = 0; i < idCount; i++) {
                if (orderIds[i] == id) {
                    idx = i;
                    break;
                }
            }

            if (idx == -1) {
                System.out.println("Error: Order ID not found.");
                return;
            }

            // Shift elements
            for (int i = idx; i < idCount - 1; i++) {
                orderIds[i] = orderIds[i + 1];
            }
            orderIds[idCount - 1] = 0;
            idCount--;
            sortedIds = null; // Invalidate sorted cache
            System.out.println("Order ID deleted.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid integer input.");
        }
    }

    private static void displayIds(String title, int[] array, int size) {
        System.out.println("\n--- " + title + " ---");
        if (size == 0) {
            System.out.println("No Order IDs in the database.");
            return;
        }
        System.out.print(" [ ");
        for (int i = 0; i < size; i++) {
            System.out.print(array[i] + (i == size - 1 ? "" : ", "));
        }
        System.out.println(" ]");
    }

    // --- RADIX SORT ALGORITHM ---

    private static void runRadixSort() {
        if (idCount == 0) {
            System.out.println("No Order IDs to sort.");
            return;
        }

        sortedIds = new int[idCount];
        System.arraycopy(orderIds, 0, sortedIds, 0, idCount);

        radixSort(sortedIds, idCount);
        System.out.println("Radix Sort completed.");
    }

    private static int getMax(int[] arr, int n) {
        int mx = arr[0];
        for (int i = 1; i < n; i++) {
            if (arr[i] > mx) {
                mx = arr[i];
            }
        }
        return mx;
    }

    private static void radixSort(int[] arr, int n) {
        int m = getMax(arr, n);

        // Run counting sort for every digit. exp is 10^i where i is current digit number
        for (int exp = 1; m / exp > 0; exp *= 10) {
            System.out.println("  [Radix Sort Pass] Sorting digit position: " + exp);
            countSort(arr, n, exp);
            displayIds("After " + exp + "s place pass", arr, n);
        }
    }

    private static void countSort(int[] arr, int n, int exp) {
        int[] output = new int[n];
        int[] count = new int[10];

        // Store count of occurrences in count[]
        for (int i = 0; i < n; i++) {
            int digit = (arr[i] / exp) % 10;
            count[digit]++;
        }

        // Change count[i] so that count[i] now contains actual position of this digit in output[]
        for (int i = 1; i < 10; i++) {
            count[i] += count[i - 1];
        }

        // Build the output array (traverse backwards for stable sort property!)
        for (int i = n - 1; i >= 0; i--) {
            int digit = (arr[i] / exp) % 10;
            output[count[digit] - 1] = arr[i];
            count[digit]--;
        }

        // Copy the output array to arr[], so that arr[] now contains sorted numbers according to current digit
        System.arraycopy(output, 0, arr, 0, n);
    }

    private static void loadDemoData() {
        idCount = 0;
        sortedIds = null;

        // Load distinct realistic order numbers of varying digit sizes (3, 4 digits)
        orderIds[idCount++] = 9821;
        orderIds[idCount++] = 1045;
        orderIds[idCount++] = 239;
        orderIds[idCount++] = 5231;
        orderIds[idCount++] = 884;
        orderIds[idCount++] = 1205;
        orderIds[idCount++] = 45;

        System.out.println("Demo Order IDs loaded successfully.");
        displayIds("Current Order IDs (Original Sequence)", orderIds, idCount);
    }
}
