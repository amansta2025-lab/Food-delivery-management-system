import java.util.Scanner;

/**
 * Module 10: Traffic Analysis using Bellman-Ford
 * Manually implements Bellman-Ford algorithm to find shortest routes with possible negative weights
 * (delays/discounts) and detect negative weight cycles in the system.
 */
public class TrafficAnalysis_using_BellmanFord {

    private static class DirectedEdge {
        int u, v; // Directed source and destination
        double weight; // Travel cost/delay (can be negative)

        DirectedEdge(int u, int v, double weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
        }
    }

    private static final int MAX_NODES = 20;
    private static String[] nodes = new String[MAX_NODES];
    private static int nodeCount = 0;

    private static final int MAX_EDGES = 100;
    private static DirectedEdge[] edges = new DirectedEdge[MAX_EDGES];
    private static int edgeCount = 0;

    /**
     * Menu-driven console runner for Bellman-Ford module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("   MODULE 10: DYNAMIC ROUTE COST (BELLMAN FORD)");
            System.out.println("=============================================");
            System.out.println("1. Add Location (Node)");
            System.out.println("2. Add Directed Edge (Road with Cost)");
            System.out.println("3. Update Edge Weight (Traffic Adjust)");
            System.out.println("4. Display Traffic Graph");
            System.out.println("5. Run Bellman-Ford & Find Shortest Paths");
            System.out.println("6. Detect Negative Cycle (Infinite Loops)");
            System.out.println("7. Load Demo Traffic Network");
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
                    addNodeMenu(scanner);
                    break;
                case 2:
                    addEdgeMenu(scanner);
                    break;
                case 3:
                    updateEdgeMenu(scanner);
                    break;
                case 4:
                    displayGraph();
                    break;
                case 5:
                    runBellmanFordMenu(scanner);
                    break;
                case 6:
                    detectNegativeCycleMenu();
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

    private static int getNodeIndex(String name) {
        for (int i = 0; i < nodeCount; i++) {
            if (nodes[i] != null && nodes[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static void addNodeMenu(Scanner scanner) {
        if (nodeCount >= MAX_NODES) {
            System.out.println("Error: Maximum location nodes limit reached.");
            return;
        }
        System.out.print("Enter Location Name: ");
        String name = scanner.nextLine().trim();
        if (getNodeIndex(name) != -1) {
            System.out.println("Error: Node already exists.");
            return;
        }
        nodes[nodeCount++] = name;
        System.out.println("Location '" + name + "' added successfully.");
    }

    private static void addEdgeMenu(Scanner scanner) {
        System.out.print("Enter Source Location: ");
        String src = scanner.nextLine().trim();
        System.out.print("Enter Destination Location: ");
        String dest = scanner.nextLine().trim();

        int u = getNodeIndex(src);
        int v = getNodeIndex(dest);

        if (u == -1 || v == -1) {
            System.out.println("Error: One or both locations do not exist.");
            return;
        }

        if (u == v) {
            System.out.println("Error: Directed loops to self not allowed.");
            return;
        }

        System.out.print("Enter Weight / Delay Cost (can be negative): ");
        double weight;
        try {
            weight = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid cost input.");
            return;
        }

        // Add edge
        if (edgeCount >= MAX_EDGES) {
            System.out.println("Error: Maximum edge limit reached.");
            return;
        }

        edges[edgeCount++] = new DirectedEdge(u, v, weight);
        System.out.println("Directed road created: " + nodes[u] + " ---> " + nodes[v] + " (Cost: " + weight + ")");
    }

    private static void updateEdgeMenu(Scanner scanner) {
        System.out.print("Enter Source Location: ");
        String src = scanner.nextLine().trim();
        System.out.print("Enter Destination Location: ");
        String dest = scanner.nextLine().trim();

        int u = getNodeIndex(src);
        int v = getNodeIndex(dest);

        if (u == -1 || v == -1) {
            System.out.println("Error: Locations not found.");
            return;
        }

        System.out.print("Enter New Weight / Delay Cost: ");
        double weight;
        try {
            weight = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid cost input.");
            return;
        }

        for (int i = 0; i < edgeCount; i++) {
            if (edges[i].u == u && edges[i].v == v) {
                edges[i].weight = weight;
                System.out.println("Updated road " + src + " ---> " + dest + " cost to " + weight);
                return;
            }
        }
        System.out.println("Error: Directed edge not found.");
    }

    private static void displayGraph() {
        System.out.println("\n--- Traffic Network Graph (Directed Weights) ---");
        if (edgeCount == 0) {
            System.out.println("No roads found.");
            return;
        }
        for (int i = 0; i < edgeCount; i++) {
            System.out.printf("  %s ---> %s (Traffic Weight: %.1f)\n",
                    nodes[edges[i].u], nodes[edges[i].v], edges[i].weight);
        }
    }

    private static void runBellmanFordMenu(Scanner scanner) {
        System.out.print("Enter Starting Location: ");
        String srcName = scanner.nextLine().trim();
        int srcIdx = getNodeIndex(srcName);

        if (srcIdx == -1) {
            System.out.println("Error: Node not found.");
            return;
        }

        double[] dist = new double[nodeCount];
        int[] parent = new int[nodeCount];

        boolean hasNegCycle = bellmanFord(srcIdx, dist, parent);

        if (hasNegCycle) {
            System.out.println("\n[CRITICAL WARNING]: NEGATIVE WEIGHT CYCLE DETECTED IN THE NETWORK!");
            System.out.println("Shortest path calculation is invalid because costs can decrease infinitely.");
        } else {
            System.out.println("\n--- Bellman-Ford Shortest Path Costs from '" + srcName + "' ---");
            for (int i = 0; i < nodeCount; i++) {
                if (dist[i] == Double.MAX_VALUE) {
                    System.out.printf("  To %-15s : Reachability: UNREACHABLE\n", nodes[i]);
                } else {
                    System.out.printf("  To %-15s : Minimum Cost: %8.1f (Via: %s)\n",
                            nodes[i], dist[i], getPathTrace(parent, i));
                }
            }
        }
    }

    private static void detectNegativeCycleMenu() {
        System.out.println("\n--- Running Negative Cycle Scanner ---");
        boolean cycleExists = false;

        // Try Bellman-Ford from all nodes (in case graph is disconnected)
        double[] dist = new double[nodeCount];
        int[] parent = new int[nodeCount];

        for (int i = 0; i < nodeCount; i++) {
            if (bellmanFord(i, dist, parent)) {
                cycleExists = true;
                break;
            }
        }

        if (cycleExists) {
            System.out.println("RESULT: Negative Weight Cycle DETECTED. An infinite discount/feedback loop exists.");
        } else {
            System.out.println("RESULT: No Negative Weight Cycle detected. All routes stable.");
        }
    }

    // --- BELLMAN-FORD ALGORITHM IMPLEMENTATION ---

    private static boolean bellmanFord(int src, double[] dist, int[] parent) {
        // Step 1: Initialize distances
        for (int i = 0; i < nodeCount; i++) {
            dist[i] = Double.MAX_VALUE;
            parent[i] = -1;
        }
        dist[src] = 0;

        // Step 2: Relax edges |V| - 1 times
        for (int i = 1; i <= nodeCount - 1; i++) {
            for (int j = 0; j < edgeCount; j++) {
                int u = edges[j].u;
                int v = edges[j].v;
                double w = edges[j].weight;

                if (dist[u] != Double.MAX_VALUE && dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    parent[v] = u;
                }
            }
        }

        // Step 3: Check for negative-weight cycles
        for (int j = 0; j < edgeCount; j++) {
            int u = edges[j].u;
            int v = edges[j].v;
            double w = edges[j].weight;

            if (dist[u] != Double.MAX_VALUE && dist[u] + w < dist[v]) {
                return true; // Negative cycle detected
            }
        }

        return false;
    }

    private static String getPathTrace(int[] parent, int dest) {
        if (parent[dest] == -1) return "Direct";
        StringBuilder path = new StringBuilder();
        int curr = dest;
        while (curr != -1) {
            path.insert(0, nodes[curr] + (curr == dest ? "" : " -> "));
            curr = parent[curr];
        }
        return path.toString();
    }

    private static void loadDemoData() {
        nodeCount = 0;
        edgeCount = 0;

        // 5 nodes in a city routing zone
        String[] demoNodes = {"Hub-Central", "Hub-North", "Hub-South", "Hub-East", "Hub-West"};
        for (String n : demoNodes) {
            nodes[nodeCount++] = n;
        }

        // Standard positive weight edges
        edges[edgeCount++] = new DirectedEdge(0, 1, 6.0);  // Central -> North (6)
        edges[edgeCount++] = new DirectedEdge(0, 2, 7.0);  // Central -> South (7)
        edges[edgeCount++] = new DirectedEdge(1, 3, 5.0);  // North -> East (5)
        edges[edgeCount++] = new DirectedEdge(2, 4, -3.0); // South -> West (-3, e.g. green corridor discount)
        edges[edgeCount++] = new DirectedEdge(4, 3, 2.0);  // West -> East (2)
        edges[edgeCount++] = new DirectedEdge(3, 2, -2.0); // East -> South (-2, green corridor discount)

        // The weights above are:
        // Central -> South (7) -> West (4) -> East (6) -> South (4) which forms:
        // South -> West (-3) -> East (2) -> South (-2) = total cycle cost -3 + 2 - 2 = -3 (Negative cycle!)
        // This is a perfect demo to show negative cycle detection!

        System.out.println("Demo traffic network loaded. (Includes a negative loop: South -> West -> East -> South)");
        displayGraph();
    }
}
