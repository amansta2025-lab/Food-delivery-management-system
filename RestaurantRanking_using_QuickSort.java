import java.util.Scanner;

/**
 * Module 13: Restaurant Ranking using Quick Sort
 * Manually implements Quick Sort to rank restaurants based on their ratings (descending order).
 */
public class RestaurantRanking_using_QuickSort {

    private static final int MAX_RESTAURANTS = 100;
    private static Restaurant[] restaurants = new Restaurant[MAX_RESTAURANTS];
    private static int restCount = 0;

    private static Restaurant[] rankedRestaurants = null;

    static {
        loadDemoData();
    }

    /**
     * Menu-driven console runner for Quick Sort module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("   MODULE 13: RESTAURANT RANKING (QUICK SORT)");
            System.out.println("=============================================");
            System.out.println("1. Add Restaurant");
            System.out.println("2. Delete Restaurant");
            System.out.println("3. Update Restaurant Rating");
            System.out.println("4. Display Current List (Unsorted/Original)");
            System.out.println("5. Perform Quick Sort (Generate Rankings)");
            System.out.println("6. Display Ranked Rankings");
            System.out.println("7. Load Demo Restaurants");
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
                    addRestaurantMenu(scanner);
                    break;
                case 2:
                    deleteRestaurantMenu(scanner);
                    break;
                case 3:
                    updateRatingMenu(scanner);
                    break;
                case 4:
                    displayRestaurants("Original Restaurant List", restaurants, restCount);
                    break;
                case 5:
                    runQuickSort();
                    break;
                case 6:
                    if (rankedRestaurants == null) {
                        System.out.println("Please run 'Perform Quick Sort' first.");
                    } else {
                        displayRestaurants("Ranked Restaurant List (Highest Rating First)", rankedRestaurants, restCount);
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

    private static void addRestaurantMenu(Scanner scanner) {
        if (restCount >= MAX_RESTAURANTS) {
            System.out.println("Error: Maximum restaurants storage reached.");
            return;
        }
        try {
            System.out.print("Enter Restaurant ID: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            // Check duplicate
            for (int i = 0; i < restCount; i++) {
                if (restaurants[i].getId() == id) {
                    System.out.println("Error: Restaurant with ID " + id + " already exists.");
                    return;
                }
            }

            System.out.print("Enter Restaurant Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter Cuisine: ");
            String cuisine = scanner.nextLine().trim();
            System.out.print("Enter Rating (0.0 to 5.0): ");
            double rating = Double.parseDouble(scanner.nextLine().trim());

            restaurants[restCount++] = new Restaurant(id, name, cuisine, rating);
            rankedRestaurants = null; // Invalidate sorted cache
            System.out.println("Restaurant added successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void deleteRestaurantMenu(Scanner scanner) {
        try {
            System.out.print("Enter Restaurant ID to Delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            int idx = -1;
            for (int i = 0; i < restCount; i++) {
                if (restaurants[i].getId() == id) {
                    idx = i;
                    break;
                }
            }

            if (idx == -1) {
                System.out.println("Error: Restaurant with ID " + id + " not found.");
                return;
            }

            // Shift elements
            for (int i = idx; i < restCount - 1; i++) {
                restaurants[i] = restaurants[i + 1];
            }
            restaurants[restCount - 1] = null;
            restCount--;
            rankedRestaurants = null; // Invalidate sorted cache
            System.out.println("Restaurant deleted successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void updateRatingMenu(Scanner scanner) {
        try {
            System.out.print("Enter Restaurant ID to Update Rating: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            Restaurant found = null;
            for (int i = 0; i < restCount; i++) {
                if (restaurants[i].getId() == id) {
                    found = restaurants[i];
                    break;
                }
            }

            if (found == null) {
                System.out.println("Error: Restaurant not found.");
                return;
            }

            System.out.print("Enter New Rating (0.0 to 5.0): ");
            double rating = Double.parseDouble(scanner.nextLine().trim());
            found.setRating(rating);
            rankedRestaurants = null; // Invalidate sorted cache
            System.out.println("Restaurant rating updated: " + found);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void displayRestaurants(String title, Restaurant[] array, int size) {
        System.out.println("\n--- " + title + " ---");
        if (size == 0) {
            System.out.println("No restaurants in database.");
            return;
        }
        for (int i = 0; i < size; i++) {
            System.out.printf("  Rank %02d: %s\n", (i + 1), array[i]);
        }
    }

    // --- QUICK SORT ALGORITHM ---

    private static void runQuickSort() {
        if (restCount == 0) {
            System.out.println("No restaurants to sort.");
            return;
        }

        rankedRestaurants = new Restaurant[restCount];
        System.arraycopy(restaurants, 0, rankedRestaurants, 0, restCount);

        quickSort(rankedRestaurants, 0, restCount - 1);
        System.out.println("Quick Sort completed. Restaurants ranked by rating (Descending).");
    }

    private static void quickSort(Restaurant[] arr, int low, int high) {
        if (low < high) {
            int pi = partition(arr, low, high);
            quickSort(arr, low, pi - 1);
            quickSort(arr, pi + 1, high);
        }
    }

    private static int partition(Restaurant[] arr, int low, int high) {
        // Use rating as pivot (sort descending)
        double pivot = arr[high].getRating();
        int i = (low - 1);

        for (int j = low; j < high; j++) {
            // Descending order: if current element's rating is greater than pivot
            if (arr[j].getRating() >= pivot) {
                i++;
                // Swap arr[i] and arr[j]
                Restaurant temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }

        // Swap arr[i+1] and pivot element arr[high]
        Restaurant temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;

        return i + 1;
    }

    private static void loadDemoData() {
        restCount = 0;
        rankedRestaurants = null;

        restaurants[restCount++] = new Restaurant(1301, "Bukhara", "North Indian Tandoor", 4.9);
        restaurants[restCount++] = new Restaurant(1302, "Karim's", "Old Delhi Mughlai", 4.5);
        restaurants[restCount++] = new Restaurant(1303, "Mavalli Tiffin Room", "South Indian Veg", 4.6);
        restaurants[restCount++] = new Restaurant(1304, "Paradise Biryani", "Hyderabadi Biryani", 4.3);
        restaurants[restCount++] = new Restaurant(1305, "Brittos", "Goan Beach Shack Cafe", 4.1);
        restaurants[restCount++] = new Restaurant(1306, "Tunday Kababi", "Galouti Kabab Special", 4.8);
        restaurants[restCount++] = new Restaurant(1307, "Indian Accent", "Indian Fusion", 4.9);

        System.out.println("Demo restaurants loaded successfully.");
        displayRestaurants("Original Restaurant List (Unsorted)", restaurants, restCount);
    }
}
