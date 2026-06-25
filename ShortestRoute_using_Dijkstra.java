import java.util.Scanner;

/**
 * Module 9: Shortest Route using Dijkstra's Algorithm
 * Manually implements Dijkstra's algorithm on a weighted delivery route network.
 * Finds the shortest path and distance between a source and a destination location.
 */
public class ShortestRoute_using_Dijkstra {

    private static class AdjEdge {
        int targetIdx;
        double weight; // Distance in km
        AdjEdge next;

        AdjEdge(int targetIdx, double weight) {
            this.targetIdx = targetIdx;
            this.weight = weight;
            this.next = null;
        }
    }

    private static final int MAX_LOCATIONS = 20;
    private static String[] locations = new String[MAX_LOCATIONS];
    private static AdjEdge[] adj = new AdjEdge[MAX_LOCATIONS];
    private static int locCount = 0;

    // Cache for last computed path results
    private static String lastSource = "";
    private static String lastDest = "";
    private static String[] lastComputedPath = null;
    private static double lastComputedDistance = -1;

    static {
        loadDemoData();
    }

    /**
     * Menu-driven console runner for Dijkstra's module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("   MODULE 9: FASTEST DELIVERY ROUTE (DIJKSTRA)");
            System.out.println("=============================================");
            System.out.println("1. Add Location");
            System.out.println("2. Add Route (Weighted Bidirectional Road)");
            System.out.println("3. Display Route Network Graph");
            System.out.println("4. Find Shortest Path between Locations");
            System.out.println("5. Show Last Computed Path");
            System.out.println("6. Show Last Computed Distance");
            System.out.println("7. Load Demo Route Network");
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
                    addRouteMenu(scanner);
                    break;
                case 3:
                    displayGraph();
                    break;
                case 4:
                    findShortestPathMenu(scanner);
                    break;
                case 5:
                    showLastPath();
                    break;
                case 6:
                    showLastDistance();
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

    private static int getLocationIndex(String name) {
        for (int i = 0; i < locCount; i++) {
            if (locations[i] != null && locations[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static void addLocationMenu(Scanner scanner) {
        if (locCount >= MAX_LOCATIONS) {
            System.out.println("Error: Maximum locations limit reached.");
            return;
        }
        System.out.print("Enter Location Name: ");
        String name = scanner.nextLine().trim();
        if (getLocationIndex(name) != -1) {
            System.out.println("Error: Location already exists.");
            return;
        }
        locations[locCount] = name;
        adj[locCount] = null;
        locCount++;
        System.out.println("Location '" + name + "' added successfully.");
    }

    private static void addRouteMenu(Scanner scanner) {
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

        if (u == v) {
            System.out.println("Error: Cannot create a route to the same location.");
            return;
        }

        System.out.print("Enter Route Distance (in km): ");
        double dist;
        try {
            dist = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid distance input.");
            return;
        }

        // Add or update route
        addRoute(u, v, dist);
        System.out.println("Route created: " + locations[u] + " <---> " + locations[v] + " (" + dist + " km)");
    }

    private static void addRoute(int u, int v, double weight) {
        // Remove existing if any to prevent duplicate roads
        removeRoute(u, v);

        AdjEdge e1 = new AdjEdge(v, weight);
        e1.next = adj[u];
        adj[u] = e1;

        AdjEdge e2 = new AdjEdge(u, weight);
        e2.next = adj[v];
        adj[v] = e2;
    }

    private static void removeRoute(int u, int v) {
        adj[u] = removeEdgeFromList(adj[u], v);
        adj[v] = removeEdgeFromList(adj[v], u);
    }

    private static AdjEdge removeEdgeFromList(AdjEdge head, int target) {
        if (head == null) return null;
        if (head.targetIdx == target) return head.next;
        AdjEdge curr = head;
        while (curr.next != null && curr.next.targetIdx != target) {
            curr = curr.next;
        }
        if (curr.next != null) {
            curr.next = curr.next.next;
        }
        return head;
    }

    private static void displayGraph() {
        System.out.println("\n--- Location Routing Network (Dijkstra Map) ---");
        if (locCount == 0) {
            System.out.println("Network is empty.");
            return;
        }
        for (int i = 0; i < locCount; i++) {
            System.out.print(locations[i] + " connects to: \n");
            AdjEdge curr = adj[i];
            if (curr == null) {
                System.out.println("  (No connections)");
            }
            while (curr != null) {
                System.out.printf("  -> %s (%.1f km)\n", locations[curr.targetIdx], curr.weight);
                curr = curr.next;
            }
        }
    }

    private static void findShortestPathMenu(Scanner scanner) {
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

        // Run Dijkstra
        dijkstra(src, dest);

        if (lastComputedDistance == Double.MAX_VALUE) {
            System.out.println("No path found between " + srcName + " and " + destName);
        } else {
            System.out.printf("Dijkstra Algorithm Complete.\nShortest Distance: %.2f km\n", lastComputedDistance);
            showLastPath();
        }
    }

    // --- DIJKSTRA'S ALGORITHM IMPLEMENTATION ---

    private static void dijkstra(int src, int dest) {
        double[] dist = new double[locCount];
        boolean[] visited = new boolean[locCount];
        int[] parent = new int[locCount];

        for (int i = 0; i < locCount; i++) {
            dist[i] = Double.MAX_VALUE;
            visited[i] = false;
            parent[i] = -1;
        }

        dist[src] = 0;

        for (int i = 0; i < locCount - 1; i++) {
            // Find vertex with minimum distance
            int u = getMinDistanceVertex(dist, visited);
            if (u == -1) break;

            visited[u] = true;

            // Stop early if destination reached
            if (u == dest) break;

            // Relax neighbors
            AdjEdge curr = adj[u];
            while (curr != null) {
                int v = curr.targetIdx;
                double weight = curr.weight;
                if (!visited[v] && dist[u] != Double.MAX_VALUE && dist[u] + weight < dist[v]) {
                    dist[v] = dist[u] + weight;
                    parent[v] = u;
                }
                curr = curr.next;
            }
        }

        // Cache results
        lastSource = locations[src];
        lastDest = locations[dest];
        lastComputedDistance = dist[dest];

        if (dist[dest] == Double.MAX_VALUE) {
            lastComputedPath = null;
            return;
        }

        // Reconstruct path
        // Count path length first
        int len = 0;
        int curr = dest;
        while (curr != -1) {
            len++;
            curr = parent[curr];
        }

        lastComputedPath = new String[len];
        curr = dest;
        for (int i = len - 1; i >= 0; i--) {
            lastComputedPath[i] = locations[curr];
            curr = parent[curr];
        }
    }

    private static int getMinDistanceVertex(double[] dist, boolean[] visited) {
        double min = Double.MAX_VALUE;
        int minIdx = -1;
        for (int i = 0; i < locCount; i++) {
            if (!visited[i] && dist[i] < min) {
                min = dist[i];
                minIdx = i;
            }
        }
        return minIdx;
    }

    private static void showLastPath() {
        if (lastComputedPath == null) {
            System.out.println("No previous path has been computed or locations are disconnected.");
            return;
        }
        System.out.println("Shortest Route Path (from '" + lastSource + "' to '" + lastDest + "'):");
        for (int i = 0; i < lastComputedPath.length; i++) {
            System.out.print(lastComputedPath[i] + (i == lastComputedPath.length - 1 ? "" : " -> "));
        }
        System.out.println();
    }

    private static void showLastDistance() {
        if (lastComputedDistance < 0) {
            System.out.println("No path computed yet.");
        } else if (lastComputedDistance == Double.MAX_VALUE) {
            System.out.println("Locations are disconnected (Distance = Infinity).");
        } else {
            System.out.printf("Shortest Route Distance (from '%s' to '%s'): %.2f km\n",
                    lastSource, lastDest, lastComputedDistance);
        }
    }

    private static void loadDemoData() {
        locCount = 0;
        for (int i = 0; i < MAX_LOCATIONS; i++) {
            locations[i] = null;
            adj[i] = null;
        }

        String[] demoLocs = {
            "Central Kitchen", // 0
            "Noida Sector 15",  // 1
            "Noida Sector 18",  // 2
            "Noida Sector 62",  // 3
            "Indirapuram",     // 4
            "Vaishali",        // 5
            "Vasundhara",      // 6
            "Kaushambi"        // 7
        };

        for (String loc : demoLocs) {
            locations[locCount++] = loc;
        }

        // Add routes representing city roads
        addRoute(0, 1, 3.5); // Central Kitchen - Sec 15 (3.5 km)
        addRoute(0, 2, 4.2); // Central Kitchen - Sec 18 (4.2 km)
        addRoute(1, 2, 2.0); // Sec 15 - Sec 18 (2.0 km)
        addRoute(1, 5, 5.0); // Sec 15 - Vaishali (5.0 km)
        addRoute(2, 3, 8.5); // Sec 18 - Sec 62 (8.5 km)
        addRoute(5, 7, 1.8); // Vaishali - Kaushambi (1.8 km)
        addRoute(5, 6, 3.0); // Vaishali - Vasundhara (3.0 km)
        addRoute(6, 4, 2.5); // Vasundhara - Indirapuram (2.5 km)
        addRoute(3, 4, 3.2); // Sec 62 - Indirapuram (3.2 km)
        addRoute(7, 0, 9.0); // Kaushambi - Central Kitchen (9.0 km)

        System.out.println("Demo city route map loaded into Dijkstra router.");
        displayGraph();
    }
}
