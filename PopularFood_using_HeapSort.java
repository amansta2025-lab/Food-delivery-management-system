import java.util.Scanner;

/**
 * Module 14: Popular Food using Heap Sort
 * Manually implements a Max-Heap of Food Items based on popularity scores.
 * Supports insert, delete, popularity adjustment, Heap Sort, and Top-K queries.
 */
public class PopularFood_using_HeapSort {

    public static class FoodItem {
        private String name;
        private int popularity; // Higher score = more popular

        public FoodItem(String name, int popularity) {
            this.name = name;
            this.popularity = popularity;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getPopularity() {
            return popularity;
        }

        public void setPopularity(int popularity) {
            this.popularity = popularity;
        }

        @Override
        public String toString() {
            return String.format("Food: %-20s | Popularity: %d", name, popularity);
        }
    }

    private static final int MAX_ITEMS = 100;
    private static FoodItem[] heap = new FoodItem[MAX_ITEMS];
    private static int heapSize = 0;

    /**
     * Menu-driven console runner for Heap module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("     MODULE 14: POPULAR FOOD ITEMS (HEAP SORT)");
            System.out.println("=============================================");
            System.out.println("1. Insert Food Item");
            System.out.println("2. Delete Food Item");
            System.out.println("3. Increase Popularity Score");
            System.out.println("4. Decrease Popularity Score");
            System.out.println("5. Display Max-Heap Structure");
            System.out.println("6. Perform Heap Sort (Display All Sorted)");
            System.out.println("7. Show Top K Popular Foods");
            System.out.println("8. Load Demo Food Items");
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
                    insertItemMenu(scanner);
                    break;
                case 2:
                    deleteItemMenu(scanner);
                    break;
                case 3:
                    adjustPopularityMenu(scanner, true);
                    break;
                case 4:
                    adjustPopularityMenu(scanner, false);
                    break;
                case 5:
                    displayHeapStructure();
                    break;
                case 6:
                    runHeapSort();
                    break;
                case 7:
                    showTopKMenu(scanner);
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

    private static void insertItemMenu(Scanner scanner) {
        if (heapSize >= MAX_ITEMS) {
            System.out.println("Error: Heap storage full.");
            return;
        }
        System.out.print("Enter Food Item Name: ");
        String name = scanner.nextLine().trim();

        // Check if item already exists
        if (findItemIndex(name) != -1) {
            System.out.println("Error: Food item '" + name + "' already exists in heap. Use Increase/Decrease choice.");
            return;
        }

        System.out.print("Enter Popularity Score (e.g., 0 to 100): ");
        int score;
        try {
            score = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid score.");
            return;
        }

        insert(new FoodItem(name, score));
        System.out.println("Food item inserted and heapified.");
    }

    private static void deleteItemMenu(Scanner scanner) {
        System.out.print("Enter Food Item Name to Delete: ");
        String name = scanner.nextLine().trim();

        int idx = findItemIndex(name);
        if (idx == -1) {
            System.out.println("Error: Food item not found.");
            return;
        }

        delete(idx);
        System.out.println("Food item deleted and heap rebalanced.");
    }

    private static void adjustPopularityMenu(Scanner scanner, boolean increase) {
        System.out.print("Enter Food Item Name: ");
        String name = scanner.nextLine().trim();

        int idx = findItemIndex(name);
        if (idx == -1) {
            System.out.println("Error: Food item not found.");
            return;
        }

        System.out.print("Enter Score Adjustment Delta: ");
        int delta;
        try {
            delta = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid delta value.");
            return;
        }

        if (!increase) {
            delta = -delta;
        }

        int oldVal = heap[idx].getPopularity();
        int newVal = oldVal + delta;
        heap[idx].setPopularity(newVal);

        // Re-heapify
        if (newVal > oldVal) {
            heapifyUp(idx);
        } else {
            heapifyDown(idx, heapSize);
        }

        System.out.println("Popularity score updated. New score: " + newVal);
    }

    private static int findItemIndex(String name) {
        for (int i = 0; i < heapSize; i++) {
            if (heap[i].getName().equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static void displayHeapStructure() {
        System.out.println("\n--- Max-Heap Array Index representation ---");
        if (heapSize == 0) {
            System.out.println("Heap is empty.");
            return;
        }
        for (int i = 0; i < heapSize; i++) {
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            String kids = "";
            if (left < heapSize) kids += " L: " + heap[left].getName() + "(" + heap[left].getPopularity() + ")";
            if (right < heapSize) kids += " R: " + heap[right].getName() + "(" + heap[right].getPopularity() + ")";
            System.out.printf("  Index %2d: %s [%s]\n", i, heap[i], kids.isEmpty() ? "Leaf" : kids);
        }
    }

    private static void showTopKMenu(Scanner scanner) {
        System.out.print("Enter value of K: ");
        int k;
        try {
            k = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number.");
            return;
        }

        if (k <= 0) {
            System.out.println("Error: K must be positive.");
            return;
        }

        int count = Math.min(k, heapSize);
        System.out.println("\n--- Top " + count + " Popular Food Items ---");

        // Temporary extract loop
        // Copy heap array and size
        FoodItem[] tempHeap = new FoodItem[heapSize];
        System.arraycopy(heap, 0, tempHeap, 0, heapSize);
        int tempSize = heapSize;

        for (int i = 0; i < count; i++) {
            FoodItem max = tempHeap[0];
            System.out.printf("  Rank %d: %s\n", (i + 1), max);

            // Move last to root and heapify down
            tempHeap[0] = tempHeap[tempSize - 1];
            tempSize--;
            tempHeapifyDown(tempHeap, 0, tempSize);
        }
    }

    // --- MAX HEAP OPERATIONS ---

    private static void insert(FoodItem item) {
        heap[heapSize] = item;
        heapifyUp(heapSize);
        heapSize++;
    }

    private static void delete(int index) {
        // Swap with last
        heap[index] = heap[heapSize - 1];
        heap[heapSize - 1] = null;
        heapSize--;

        if (index < heapSize) {
            // Re-heapify at index
            heapifyDown(index, heapSize);
            heapifyUp(index);
        }
    }

    private static void heapifyUp(int i) {
        int parent = (i - 1) / 2;
        while (i > 0 && heap[i].getPopularity() > heap[parent].getPopularity()) {
            // Swap
            FoodItem temp = heap[i];
            heap[i] = heap[parent];
            heap[parent] = temp;

            i = parent;
            parent = (i - 1) / 2;
        }
    }

    private static void heapifyDown(int i, int size) {
        int largest = i;
        int left = 2 * i + 1;
        int right = 2 * i + 2;

        if (left < size && heap[left].getPopularity() > heap[largest].getPopularity()) {
            largest = left;
        }
        if (right < size && heap[right].getPopularity() > heap[largest].getPopularity()) {
            largest = right;
        }

        if (largest != i) {
            FoodItem swap = heap[i];
            heap[i] = heap[largest];
            heap[largest] = swap;

            heapifyDown(largest, size);
        }
    }

    private static void tempHeapifyDown(FoodItem[] arr, int i, int size) {
        int largest = i;
        int left = 2 * i + 1;
        int right = 2 * i + 2;

        if (left < size && arr[left].getPopularity() > arr[largest].getPopularity()) {
            largest = left;
        }
        if (right < size && arr[right].getPopularity() > arr[largest].getPopularity()) {
            largest = right;
        }

        if (largest != i) {
            FoodItem swap = arr[i];
            arr[i] = arr[largest];
            arr[largest] = swap;

            tempHeapifyDown(arr, largest, size);
        }
    }

    // --- HEAP SORT ---

    private static void runHeapSort() {
        if (heapSize == 0) {
            System.out.println("No items in heap to sort.");
            return;
        }

        // Copy heap array
        FoodItem[] sorted = new FoodItem[heapSize];
        System.arraycopy(heap, 0, sorted, 0, heapSize);
        int currentSize = heapSize;

        // Perform heap sort: extract max and place at end
        for (int i = currentSize - 1; i > 0; i--) {
            // Move current root to end
            FoodItem temp = sorted[0];
            sorted[0] = sorted[i];
            sorted[i] = temp;

            // call max heapify on the reduced heap
            tempHeapifyDown(sorted, 0, i);
        }

        // Output results. Since it sorted ascending, we can print it descending for popular priority
        System.out.println("\n--- Heap Sort Results (Popularity Descending) ---");
        int rank = 1;
        for (int i = heapSize - 1; i >= 0; i--) {
            System.out.printf("  Sorted %02d: %s\n", rank++, sorted[i]);
        }
    }

    private static void loadDemoData() {
        heapSize = 0;
        for (int i = 0; i < MAX_ITEMS; i++) heap[i] = null;

        // Realistic Indian food popularity counts (clicks/orders in a day)
        insert(new FoodItem("Chicken Biryani", 95));
        insert(new FoodItem("Samosa Chai Combo", 88));
        insert(new FoodItem("Butter Chicken Combo", 82));
        insert(new FoodItem("Masala Dosa", 76));
        insert(new FoodItem("Paneer Tikka Roll", 70));
        insert(new FoodItem("Chole Bhature", 90));
        insert(new FoodItem("Gulab Jamun", 65));

        System.out.println("Demo food items loaded into Max-Heap.");
        displayHeapStructure();
    }
}
