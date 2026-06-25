import java.util.Scanner;

/**
 * Module 8: Minimum Spanning Tree (MST)
 * Manually implements Prim's and Kruskal's MST algorithms to optimize connectivity
 * costs between key delivery hubs.
 */
public class DeliveryHub_using_MST {

    private static class Edge {
        int u, v; // Indices of hubs
        int weight; // Cost of connection

        Edge(int u, int v, int weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
        }
    }

    private static final int MAX_HUBS = 20;
    private static String[] hubs = new String[MAX_HUBS];
    private static int hubCount = 0;

    private static final int MAX_EDGES = 100;
    private static Edge[] edges = new Edge[MAX_EDGES];
    private static int edgeCount = 0;

    private static int lastMstCost = 0;

    static {
        loadDemoData();
    }

    /**
     * Menu-driven console runner for MST module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("     MODULE 8: DELIVERY HUB OPTIMIZATION (MST)");
            System.out.println("=============================================");
            System.out.println("1. Add Hub");
            System.out.println("2. Add Connection (Weighted Edge)");
            System.out.println("3. Display Hub Network");
            System.out.println("4. Run Prim's Algorithm");
            System.out.println("5. Run Kruskal's Algorithm");
            System.out.println("6. Show Last MST Total Cost");
            System.out.println("7. Load Demo Hub Network");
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
                    addHubMenu(scanner);
                    break;
                case 2:
                    addConnectionMenu(scanner);
                    break;
                case 3:
                    displayHubsNetwork();
                    break;
                case 4:
                    runPrim();
                    break;
                case 5:
                    runKruskal();
                    break;
                case 6:
                    System.out.println("Total Cost of Last Computed MST: INR " + lastMstCost);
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

    private static int getHubIndex(String name) {
        for (int i = 0; i < hubCount; i++) {
            if (hubs[i] != null && hubs[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static void addHubMenu(Scanner scanner) {
        if (hubCount >= MAX_HUBS) {
            System.out.println("Error: Maximum hub count reached.");
            return;
        }
        System.out.print("Enter Hub Name: ");
        String name = scanner.nextLine().trim();
        if (getHubIndex(name) != -1) {
            System.out.println("Error: Hub already exists.");
            return;
        }
        hubs[hubCount++] = name;
        System.out.println("Hub '" + name + "' added successfully.");
    }

    private static void addConnectionMenu(Scanner scanner) {
        System.out.print("Enter Source Hub: ");
        String src = scanner.nextLine().trim();
        System.out.print("Enter Destination Hub: ");
        String dest = scanner.nextLine().trim();

        int u = getHubIndex(src);
        int v = getHubIndex(dest);

        if (u == -1 || v == -1) {
            System.out.println("Error: One or both hubs do not exist.");
            return;
        }

        if (u == v) {
            System.out.println("Error: Cannot connect hub to itself.");
            return;
        }

        System.out.print("Enter Connection Cost (weight in INR): ");
        int cost;
        try {
            cost = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid cost input.");
            return;
        }

        // Check if edge already exists, update weight if so
        for (int i = 0; i < edgeCount; i++) {
            if ((edges[i].u == u && edges[i].v == v) || (edges[i].u == v && edges[i].v == u)) {
                edges[i].weight = cost;
                System.out.println("Updated connection cost between " + src + " and " + dest + " to " + cost);
                return;
            }
        }

        if (edgeCount >= MAX_EDGES) {
            System.out.println("Error: Maximum connection limit reached.");
            return;
        }

        edges[edgeCount++] = new Edge(u, v, cost);
        System.out.println("Connection created between " + hubs[u] + " and " + hubs[v] + " with cost: " + cost);
    }

    private static void displayHubsNetwork() {
        System.out.println("\n--- Hub Connection Network ---");
        if (edgeCount == 0) {
            System.out.println("No connections found.");
            return;
        }
        for (int i = 0; i < edgeCount; i++) {
            System.out.printf("%s <---> %s (Cost: INR %d)\n",
                    hubs[edges[i].u], hubs[edges[i].v], edges[i].weight);
        }
    }

    // --- PRIM'S ALGORITHM (Node-selection based) ---

    private static void runPrim() {
        if (hubCount == 0) {
            System.out.println("No hubs in the network.");
            return;
        }

        System.out.println("\n--- Prim's MST Execution ---");
        boolean[] visited = new boolean[hubCount];
        int mstEdges = 0;
        lastMstCost = 0;

        visited[0] = true; // Start from the first hub

        while (mstEdges < hubCount - 1) {
            int min = Integer.MAX_VALUE;
            int minU = -1, minV = -1;

            // Find the minimum weight edge from visited set to unvisited set
            for (int i = 0; i < edgeCount; i++) {
                int u = edges[i].u;
                int v = edges[i].v;
                int w = edges[i].weight;

                if (visited[u] && !visited[v]) {
                    if (w < min) {
                        min = w;
                        minU = u;
                        minV = v;
                    }
                } else if (visited[v] && !visited[u]) {
                    if (w < min) {
                        min = w;
                        minU = v;
                        minV = u;
                    }
                }
            }

            if (minU != -1 && minV != -1) {
                visited[minV] = true;
                System.out.printf("  Added connection: %s <---> %s (Cost: INR %d)\n",
                        hubs[minU], hubs[minV], min);
                lastMstCost += min;
                mstEdges++;
            } else {
                // Graph is not connected, break
                System.out.println("Warning: Graph is disconnected. Prim's completed on current component.");
                break;
            }
        }
        System.out.println("Prim's MST Total Cost: INR " + lastMstCost);
    }

    // --- KRUSKAL'S ALGORITHM (Edge-sorting based using DSU) ---

    private static void runKruskal() {
        if (hubCount == 0) {
            System.out.println("No hubs in the network.");
            return;
        }

        System.out.println("\n--- Kruskal's MST Execution ---");

        // Copy and Sort Edges manually by weight (Selection Sort)
        Edge[] sortedEdges = new Edge[edgeCount];
        System.arraycopy(edges, 0, sortedEdges, 0, edgeCount);

        for (int i = 0; i < edgeCount - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < edgeCount; j++) {
                if (sortedEdges[j].weight < sortedEdges[minIdx].weight) {
                    minIdx = j;
                }
            }
            Edge temp = sortedEdges[minIdx];
            sortedEdges[minIdx] = sortedEdges[i];
            sortedEdges[i] = temp;
        }

        // Initialize DSU
        int[] parent = new int[hubCount];
        int[] rank = new int[hubCount];
        for (int i = 0; i < hubCount; i++) {
            parent[i] = i;
            rank[i] = 0;
        }

        int mstEdges = 0;
        lastMstCost = 0;

        for (int i = 0; i < edgeCount; i++) {
            int u = sortedEdges[i].u;
            int v = sortedEdges[i].v;
            int w = sortedEdges[i].weight;

            int rootU = find(parent, u);
            int rootV = find(parent, v);

            if (rootU != rootV) {
                // Union the sets
                union(parent, rank, rootU, rootV);
                System.out.printf("  Added connection: %s <---> %s (Cost: INR %d)\n",
                        hubs[u], hubs[v], w);
                lastMstCost += w;
                mstEdges++;

                if (mstEdges == hubCount - 1) {
                    break;
                }
            }
        }

        if (mstEdges < hubCount - 1) {
            System.out.println("Warning: Graph is disconnected. Kruskal's spanned reachable components only.");
        }
        System.out.println("Kruskal's MST Total Cost: INR " + lastMstCost);
    }

    private static int find(int[] parent, int i) {
        if (parent[i] == i) {
            return i;
        }
        return parent[i] = find(parent, parent[i]); // Path compression
    }

    private static void union(int[] parent, int[] rank, int rootU, int rootV) {
        if (rank[rootU] < rank[rootV]) {
            parent[rootU] = rootV;
        } else if (rank[rootU] > rank[rootV]) {
            parent[rootV] = rootU;
        } else {
            parent[rootV] = rootU;
            rank[rootU]++;
        }
    }

    private static void loadDemoData() {
        hubCount = 0;
        edgeCount = 0;

        // India major hubs
        String[] demoHubs = {"Delhi-NCR", "Mumbai", "Bangalore", "Kolkata", "Chennai", "Hyderabad"};
        for (String h : demoHubs) {
            hubs[hubCount++] = h;
        }

        // Add connections with demo costs representing interconnect cables or transit channels
        edges[edgeCount++] = new Edge(0, 1, 1400); // Delhi - Mumbai
        edges[edgeCount++] = new Edge(0, 3, 1300); // Delhi - Kolkata
        edges[edgeCount++] = new Edge(1, 2, 1000); // Mumbai - Bangalore
        edges[edgeCount++] = new Edge(1, 5, 700);  // Mumbai - Hyderabad
        edges[edgeCount++] = new Edge(2, 4, 350);  // Bangalore - Chennai
        edges[edgeCount++] = new Edge(2, 5, 500);  // Bangalore - Hyderabad
        edges[edgeCount++] = new Edge(3, 4, 1600); // Kolkata - Chennai
        edges[edgeCount++] = new Edge(4, 5, 600);  // Chennai - Hyderabad

        System.out.println("Demo India regional delivery hubs network loaded successfully.");
        displayHubsNetwork();
    }
}
