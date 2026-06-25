import java.util.Scanner;

/**
 * Module 11: Route Optimization using Floyd-Warshall
 * Manually implements Floyd-Warshall all-pairs shortest path algorithm.
 * Maintains distance matrices and path reconstruction tables.
 */
public class RouteOptimization_using_FloydWarshall {

    private static final int MAX_LOCS = 10;
    private static String[] locations = new String[MAX_LOCS];
    private static int locCount = 0;

    private static double[][] adjMatrix = new double[MAX_LOCS][MAX_LOCS];
    private static double[][] distMatrix = new double[MAX_LOCS][MAX_LOCS];
    private static int[][] nextMatrix = new int[MAX_LOCS][MAX_LOCS];

    private static boolean isComputed = false;

    /**
     * Menu-driven console runner for Floyd-Warshall module.
     */
    public static void run(Scanner scanner) {
        // Initialize adjacency matrix if not done
        if (locCount == 0) {
            resetMatrices();
        }

        while (true) {
            System.out.println("\n=============================================");
            System.out.println("   MODULE 11: ROUTE OPTIMIZATION (FLOYD WARSHALL)");
            System.out.println("=============================================");
            System.out.println("1. Add Location");
            System.out.println("2. Add Direct Route Connection (Edge)");
            System.out.println("3. Display Adjacency Matrix (Direct Paths)");
            System.out.println("4. Compute All-Pairs Shortest Paths");
            System.out.println("5. Print Shortest Distance Matrix");
            System.out.println("6. Show Shortest Path Between Two Locations");
            System.out.println("7. Load Demo Routing Network");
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
                    addLocationMenu(scanner);
                    break;
                case 2:
                    addConnectionMenu(scanner);
                    break;
                case 3:
                    displayMatrix("Direct Adjacency Matrix", adjMatrix);
                    break;
                case 4:
                    computeFloydWarshall();
                    break;
                case 5:
                    if (!isComputed) {
                        System.out.println("Please run 'Compute All-Pairs Shortest Paths' first.");
                    } else {
                        displayMatrix("Shortest Distance Matrix (Floyd-Warshall)", distMatrix);
                    }
                    break;
                case 6:
                    showPathMenu(scanner);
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

    private static void resetMatrices() {
        for (int i = 0; i < MAX_LOCS; i++) {
            for (int j = 0; j < MAX_LOCS; j++) {
                if (i == j) {
                    adjMatrix[i][j] = 0;
                } else {
                    adjMatrix[i][j] = Double.POSITIVE_INFINITY;
                }
                distMatrix[i][j] = Double.POSITIVE_INFINITY;
                nextMatrix[i][j] = -1;
            }
        }
        locCount = 0;
        isComputed = false;
    }

    private static int getLocationIndex(String name) {
        for (int i = 0; i < locCount; i++) {
            if (locations[i] != null && locations[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static void addLocationMenu(Scanner scanner) {
        if (locCount >= MAX_LOCS) {
            System.out.println("Error: Maximum location limit of " + MAX_LOCS + " reached.");
            return;
        }
        System.out.print("Enter Location Name: ");
        String name = scanner.nextLine().trim();
        if (getLocationIndex(name) != -1) {
            System.out.println("Error: Location already exists.");
            return;
        }
        locations[locCount++] = name;
        isComputed = false; // Reset computations
        System.out.println("Location '" + name + "' added successfully.");
    }

    private static void addConnectionMenu(Scanner scanner) {
        System.out.print("Enter Source Location: ");
        String src = scanner.nextLine().trim();
        System.out.print("Enter Destination Location: ");
        String dest = scanner.nextLine().trim();

        int u = getLocationIndex(src);
        int v = getLocationIndex(dest);

        if (u == -1 || v == -1) {
            System.out.println("Error: One or both locations do not exist.");
            return;
        }

        System.out.print("Enter Direct Distance (in km): ");
        double weight;
        try {
            weight = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
            return;
        }

        adjMatrix[u][v] = weight;
        adjMatrix[v][u] = weight; // Bidirectional
        isComputed = false; // Reset computations
        System.out.println("Created route connection: " + locations[u] + " <---> " + locations[v] + " (" + weight + " km)");
    }

    private static void displayMatrix(String title, double[][] matrix) {
        System.out.println("\n--- " + title + " ---");
        if (locCount == 0) {
            System.out.println("Matrix is empty.");
            return;
        }

        // Print header
        System.out.printf("%-15s", "");
        for (int i = 0; i < locCount; i++) {
            System.out.printf("%-15s", locations[i]);
        }
        System.out.println("\n" + "-".repeat(15 + 15 * locCount));

        for (int i = 0; i < locCount; i++) {
            System.out.printf("%-15s", locations[i]);
            for (int j = 0; j < locCount; j++) {
                if (matrix[i][j] == Double.POSITIVE_INFINITY) {
                    System.out.printf("%-15s", "INF");
                } else {
                    System.out.printf("%-15.2f", matrix[i][j]);
                }
            }
            System.out.println();
        }
    }

    // --- FLOYD-WARSHALL ALGORITHM ---

    private static void computeFloydWarshall() {
        if (locCount == 0) {
            System.out.println("No locations defined yet.");
            return;
        }

        // Initialize dist and next tables
        for (int i = 0; i < locCount; i++) {
            for (int j = 0; j < locCount; j++) {
                distMatrix[i][j] = adjMatrix[i][j];
                if (adjMatrix[i][j] != Double.POSITIVE_INFINITY && i != j) {
                    nextMatrix[i][j] = j;
                } else {
                    nextMatrix[i][j] = -1;
                }
            }
        }

        // Run core dynamic programming triple loop
        for (int k = 0; k < locCount; k++) {
            for (int i = 0; i < locCount; i++) {
                for (int j = 0; j < locCount; j++) {
                    if (distMatrix[i][k] != Double.POSITIVE_INFINITY &&
                        distMatrix[k][j] != Double.POSITIVE_INFINITY) {

                        if (distMatrix[i][k] + distMatrix[k][j] < distMatrix[i][j]) {
                            distMatrix[i][j] = distMatrix[i][k] + distMatrix[k][j];
                            nextMatrix[i][j] = nextMatrix[i][k];
                        }
                    }
                }
            }
        }

        isComputed = true;
        System.out.println("All-Pairs Shortest Paths computed successfully via Floyd-Warshall.");
    }

    private static void showPathMenu(Scanner scanner) {
        if (!isComputed) {
            System.out.println("Please run 'Compute All-Pairs Shortest Paths' first.");
            return;
        }

        System.out.print("Enter Source Location Name: ");
        String srcName = scanner.nextLine().trim();
        System.out.print("Enter Destination Location Name: ");
        String destName = scanner.nextLine().trim();

        int src = getLocationIndex(srcName);
        int dest = getLocationIndex(destName);

        if (src == -1 || dest == -1) {
            System.out.println("Error: One or both locations do not exist.");
            return;
        }

        if (distMatrix[src][dest] == Double.POSITIVE_INFINITY) {
            System.out.println("No path exists between " + srcName + " and " + destName);
            return;
        }

        System.out.printf("Shortest Distance: %.2f km\n", distMatrix[src][dest]);
        System.out.print("Optimal Path: " + srcName);

        int curr = src;
        while (curr != dest) {
            curr = nextMatrix[curr][dest];
            if (curr == -1) {
                System.out.print(" -> (Broken Path)");
                break;
            }
            System.out.print(" -> " + locations[curr]);
        }
        System.out.println();
    }

    private static void loadDemoData() {
        resetMatrices();

        // Add 5 locations
        String[] demoLocs = {"Dwarka", "Janakpuri", "Rajouri", "Connaught-Place", "Karol-Bagh"};
        for (String dl : demoLocs) {
            locations[locCount++] = dl;
        }

        // Add route weights (some paths direct, others require multi-hop)
        adjMatrix[0][1] = 4.0;  // Dwarka <-> Janakpuri (4.0)
        adjMatrix[1][0] = 4.0;
        adjMatrix[1][2] = 3.0;  // Janakpuri <-> Rajouri (3.0)
        adjMatrix[2][1] = 3.0;
        adjMatrix[2][4] = 2.5;  // Rajouri <-> Karol-Bagh (2.5)
        adjMatrix[4][2] = 2.5;
        adjMatrix[4][3] = 4.0;  // Karol-Bagh <-> CP (4.0)
        adjMatrix[3][4] = 4.0;
        adjMatrix[0][4] = 12.0; // Dwarka <-> Karol-Bagh (Directly is long: 12.0, but via Janakpuri & Rajouri is 4+3+2.5 = 9.5!)
        adjMatrix[4][0] = 12.0;

        System.out.println("Demo city route matrix loaded. Direct long roads vs multi-hop optimizations are ready.");
        displayMatrix("Direct Adjacency Matrix", adjMatrix);
    }
}
