import java.util.Scanner;

/**
 * Module 17: Delivery Capacity using Fractional Knapsack
 * Manually implements the greedy Fractional Knapsack algorithm to maximize delivery value
 * (tip/fee profit) given a delivery partner's maximum weight capacity.
 */
public class DeliveryCapacity_using_FractionalKnapsack {

    public static class DeliveryPackage {
        private String name;
        private double weight; // Weight in kg
        private double value;  // Value in INR (e.g. tip or delivery fee)

        public DeliveryPackage(String name, double weight, double value) {
            this.name = name;
            this.weight = weight;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public double getWeight() {
            return weight;
        }

        public void setWeight(double weight) {
            this.weight = weight;
        }

        public double getValue() {
            return value;
        }

        public void setValue(double value) {
            this.value = value;
        }

        public double getRatio() {
            return value / weight;
        }

        @Override
        public String toString() {
            return String.format("Pkg: %-15s | Weight: %5.1f kg | Value: INR %7.1f | Ratio: %5.2f",
                    name, weight, value, getRatio());
        }
    }

    private static class SelectedItem {
        DeliveryPackage pkg;
        double fraction; // Fraction taken (0.0 to 1.0)

        SelectedItem(DeliveryPackage pkg, double fraction) {
            this.pkg = pkg;
            this.fraction = fraction;
        }
    }

    private static final int MAX_PACKAGES = 100;
    private static DeliveryPackage[] packages = new DeliveryPackage[MAX_PACKAGES];
    private static int packageCount = 0;

    private static SelectedItem[] selectedItems = null;
    private static int selectedCount = 0;
    private static double lastTotalProfit = 0.0;
    private static double lastCapacityLimit = 0.0;

    /**
     * Menu-driven console runner for Fractional Knapsack module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("   MODULE 17: DELIVERY CAPACITY (FRACTIONAL)");
            System.out.println("=============================================");
            System.out.println("1. Add Package");
            System.out.println("2. Delete Package");
            System.out.println("3. Update Package Details");
            System.out.println("4. Display All Packages");
            System.out.println("5. Optimize Capacity (Fractional Knapsack)");
            System.out.println("6. Display Selected Packages from Last Run");
            System.out.println("7. Load Demo Packages");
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
                    addPackageMenu(scanner);
                    break;
                case 2:
                    deletePackageMenu(scanner);
                    break;
                case 3:
                    updatePackageMenu(scanner);
                    break;
                case 4:
                    displayPackages("Available Packages in Warehouse", packages, packageCount);
                    break;
                case 5:
                    optimizeCapacityMenu(scanner);
                    break;
                case 6:
                    showSelections();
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

    private static int getPackageIndex(String name) {
        for (int i = 0; i < packageCount; i++) {
            if (packages[i] != null && packages[i].getName().equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static void addPackageMenu(Scanner scanner) {
        if (packageCount >= MAX_PACKAGES) {
            System.out.println("Error: Package storage full.");
            return;
        }
        try {
            System.out.print("Enter Package Name: ");
            String name = scanner.nextLine().trim();
            if (getPackageIndex(name) != -1) {
                System.out.println("Error: Package with this name already exists.");
                return;
            }

            System.out.print("Enter Package Weight (kg): ");
            double weight = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter Package Value/Fee (INR): ");
            double value = Double.parseDouble(scanner.nextLine().trim());

            if (weight <= 0 || value <= 0) {
                System.out.println("Error: Weight and value must be positive numbers.");
                return;
            }

            packages[packageCount++] = new DeliveryPackage(name, weight, value);
            selectedItems = null; // Reset selections cache
            System.out.println("Package added.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void deletePackageMenu(Scanner scanner) {
        System.out.print("Enter Package Name to Delete: ");
        String name = scanner.nextLine().trim();
        int idx = getPackageIndex(name);
        if (idx == -1) {
            System.out.println("Error: Package not found.");
            return;
        }

        // Shift elements
        for (int i = idx; i < packageCount - 1; i++) {
            packages[i] = packages[i + 1];
        }
        packages[packageCount - 1] = null;
        packageCount--;
        selectedItems = null; // Reset selections cache
        System.out.println("Package deleted successfully.");
    }

    private static void updatePackageMenu(Scanner scanner) {
        System.out.print("Enter Package Name to Update: ");
        String name = scanner.nextLine().trim();
        int idx = getPackageIndex(name);
        if (idx == -1) {
            System.out.println("Error: Package not found.");
            return;
        }
        try {
            System.out.print("Enter New Weight (kg): ");
            double weight = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter New Value/Fee (INR): ");
            double value = Double.parseDouble(scanner.nextLine().trim());

            if (weight <= 0 || value <= 0) {
                System.out.println("Error: Weight and value must be positive numbers.");
                return;
            }

            packages[idx].setWeight(weight);
            packages[idx].setValue(value);
            selectedItems = null; // Reset selections cache
            System.out.println("Package details updated: " + packages[idx]);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void displayPackages(String title, DeliveryPackage[] array, int size) {
        System.out.println("\n--- " + title + " ---");
        if (size == 0) {
            System.out.println("No packages found.");
            return;
        }
        for (int i = 0; i < size; i++) {
            System.out.println("  " + array[i]);
        }
    }

    // --- FRACTIONAL KNAPSACK ALGORITHM ---

    private static void optimizeCapacityMenu(Scanner scanner) {
        if (packageCount == 0) {
            System.out.println("No packages in warehouse.");
            return;
        }
        System.out.print("Enter Maximum Vehicle Weight Capacity (kg): ");
        double capacity;
        try {
            capacity = Double.parseDouble(scanner.nextLine().trim());
            if (capacity <= 0) {
                System.out.println("Error: Capacity must be positive.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
            return;
        }

        lastCapacityLimit = capacity;

        // Step 1: Copy and Sort packages by ratio descending (Selection Sort)
        DeliveryPackage[] sorted = new DeliveryPackage[packageCount];
        System.arraycopy(packages, 0, sorted, 0, packageCount);

        for (int i = 0; i < packageCount - 1; i++) {
            int maxIdx = i;
            for (int j = i + 1; j < packageCount; j++) {
                if (sorted[j].getRatio() > sorted[maxIdx].getRatio()) {
                    maxIdx = j;
                }
            }
            DeliveryPackage temp = sorted[maxIdx];
            sorted[maxIdx] = sorted[i];
            sorted[i] = temp;
        }

        // Step 2: Fill knapsack fractionally
        selectedItems = new SelectedItem[packageCount];
        selectedCount = 0;
        lastTotalProfit = 0.0;

        double currentWeight = 0.0;
        System.out.println("\n--- Steps of Fractional Selection (Sorted by Profit/Weight Ratio) ---");

        for (int i = 0; i < packageCount; i++) {
            if (currentWeight + sorted[i].getWeight() <= capacity) {
                // Take full package
                currentWeight += sorted[i].getWeight();
                lastTotalProfit += sorted[i].getValue();
                selectedItems[selectedCount++] = new SelectedItem(sorted[i], 1.0);
                System.out.printf("  Added FULL: %s (Weight: %.1f kg, Value: INR %.1f)\n",
                        sorted[i].getName(), sorted[i].getWeight(), sorted[i].getValue());
            } else {
                // Take fraction
                double remaining = capacity - currentWeight;
                if (remaining > 0) {
                    double fraction = remaining / sorted[i].getWeight();
                    double partialVal = sorted[i].getValue() * fraction;
                    currentWeight += remaining;
                    lastTotalProfit += partialVal;
                    selectedItems[selectedCount++] = new SelectedItem(sorted[i], fraction);
                    System.out.printf("  Added %.1f%% FRACTION of %s: (Weight: %.1f kg, Partial Value: INR %.1f)\n",
                            fraction * 100, sorted[i].getName(), remaining, partialVal);
                }
                break; // Knapsack is full
            }
        }

        System.out.printf("\nOptimization Complete. Total Value Loaded: INR %.2f | Total Weight: %.2f / %.2f kg\n",
                lastTotalProfit, currentWeight, capacity);
    }

    private static void showSelections() {
        if (selectedItems == null) {
            System.out.println("No optimization calculations found. Run 'Optimize Capacity' first.");
            return;
        }
        System.out.printf("\n--- Loading Bill of Lading (Max Capacity: %.1f kg) ---\n", lastCapacityLimit);
        for (int i = 0; i < selectedCount; i++) {
            SelectedItem si = selectedItems[i];
            if (si.fraction == 1.0) {
                System.out.printf("  [100%%] %-15s | Weight: %5.1f kg | Value: INR %7.1f\n",
                        si.pkg.getName(), si.pkg.getWeight(), si.pkg.getValue());
            } else {
                System.out.printf("  [%3.0f%%] %-15s | Weight: %5.1f kg (out of %.1f) | Value: INR %7.1f (out of %.1f)\n",
                        si.fraction * 100, si.pkg.getName(), si.pkg.getWeight() * si.fraction, si.pkg.getWeight(),
                        si.pkg.getValue() * si.fraction, si.pkg.getValue());
            }
        }
        System.out.printf("----------------------------------------------------\nTotal Maximized Value: INR %.2f\n", lastTotalProfit);
    }

    private static void loadDemoData() {
        packageCount = 0;
        selectedItems = null;

        // Load 6 delivery packages with distinct sizes and delivery value ratios
        packages[packageCount++] = new DeliveryPackage("Special Biryani Box", 8.0, 480.0);  // ratio = 60
        packages[packageCount++] = new DeliveryPackage("Tandoori Platter", 15.0, 750.0); // ratio = 50
        packages[packageCount++] = new DeliveryPackage("Beverage Crates", 20.0, 600.0);   // ratio = 30
        packages[packageCount++] = new DeliveryPackage("Dessert Hampers", 5.0, 450.0);    // ratio = 90 (High Priority!)
        packages[packageCount++] = new DeliveryPackage("Family Meal Deal", 12.0, 720.0);  // ratio = 60
        packages[packageCount++] = new DeliveryPackage("Bulk Buffet Bowls", 30.0, 1200.0); // ratio = 40

        System.out.println("Demo package data loaded successfully.");
        displayPackages("Warehouse Inventory", packages, packageCount);
    }
}
