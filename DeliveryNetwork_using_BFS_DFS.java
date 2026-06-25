import java.util.Scanner;

/**
 * Module 7: Delivery Network using BFS and DFS
 * Manually implements a graph of delivery zones (vertices) and roads (edges)
 * using an Adjacency List structure.
 */
public class DeliveryNetwork_using_BFS_DFS {

    private static class AdjNode {
        int vertexIdx;
        AdjNode next;

        AdjNode(int vertexIdx) {
            this.vertexIdx = vertexIdx;
            this.next = null;
        }
    }

    private static final int MAX_ZONES = 50;
    private static String[] zones = new String[MAX_ZONES];
    private static AdjNode[] adj = new AdjNode[MAX_ZONES];
    private static int zoneCount = 0;

    static {
        loadDemoData();
    }

    /**
     * Menu-driven console runner for BFS/DFS graph module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("   MODULE 7: DELIVERY NETWORK (BFS/DFS)");
            System.out.println("=============================================");
            System.out.println("1. Add Delivery Zone");
            System.out.println("2. Remove Delivery Zone");
            System.out.println("3. Add Road (Edge)");
            System.out.println("4. Remove Road (Edge)");
            System.out.println("5. Display Delivery Network Graph");
            System.out.println("6. Perform Breadth First Search (BFS)");
            System.out.println("7. Perform Depth First Search (DFS)");
            System.out.println("8. Check Network Connectivity");
            System.out.println("9. Find Connected Components");
            System.out.println("10. Load Demo Network Data");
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
                    addZoneMenu(scanner);
                    break;
                case 2:
                    removeZoneMenu(scanner);
                    break;
                case 3:
                    addEdgeMenu(scanner);
                    break;
                case 4:
                    removeEdgeMenu(scanner);
                    break;
                case 5:
                    displayGraph();
                    break;
                case 6:
                    bfsMenu(scanner);
                    break;
                case 7:
                    dfsMenu(scanner);
                    break;
                case 8:
                    checkConnectivity();
                    break;
                case 9:
                    findConnectedComponents();
                    break;
                case 10:
                    loadDemoData();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static int getZoneIndex(String name) {
        for (int i = 0; i < zoneCount; i++) {
            if (zones[i] != null && zones[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static void addZoneMenu(Scanner scanner) {
        if (zoneCount >= MAX_ZONES) {
            System.out.println("Error: Maximum delivery zones reached.");
            return;
        }
        System.out.print("Enter Delivery Zone Name: ");
        String name = scanner.nextLine().trim();
        if (getZoneIndex(name) != -1) {
            System.out.println("Error: Zone already exists.");
            return;
        }
        zones[zoneCount] = name;
        adj[zoneCount] = null;
        zoneCount++;
        System.out.println("Zone '" + name + "' added successfully.");
    }

    private static void removeZoneMenu(Scanner scanner) {
        System.out.print("Enter Zone Name to Remove: ");
        String name = scanner.nextLine().trim();
        int idx = getZoneIndex(name);
        if (idx == -1) {
            System.out.println("Error: Zone not found.");
            return;
        }

        // Remove all edges to and from this node
        // First delete it from the adjacency lists of other nodes
        for (int i = 0; i < zoneCount; i++) {
            if (i != idx) {
                adj[i] = removeEdgeFromList(adj[i], idx);
            }
        }

        // Free this node's adj list
        adj[idx] = null;

        // Shift names and adj lists
        for (int i = idx; i < zoneCount - 1; i++) {
            zones[i] = zones[i + 1];
            adj[i] = adj[i + 1];
            // Shift the indices in all other lists
            shiftEdgeIndices(i + 1, i);
        }

        zones[zoneCount - 1] = null;
        adj[zoneCount - 1] = null;
        zoneCount--;
        System.out.println("Zone '" + name + "' removed from network.");
    }

    private static void shiftEdgeIndices(int oldIdx, int newIdx) {
        for (int i = 0; i < zoneCount; i++) {
            AdjNode curr = adj[i];
            while (curr != null) {
                if (curr.vertexIdx == oldIdx) {
                    curr.vertexIdx = newIdx;
                } else if (curr.vertexIdx > oldIdx) {
                    curr.vertexIdx--; // Account for shift of downstream indices
                }
                curr = curr.next;
            }
        }
    }

    private static AdjNode removeEdgeFromList(AdjNode head, int target) {
        if (head == null) return null;
        if (head.vertexIdx == target) {
            return head.next;
        }
        AdjNode curr = head;
        while (curr.next != null && curr.next.vertexIdx != target) {
            curr = curr.next;
        }
        if (curr.next != null) {
            curr.next = curr.next.next;
        }
        return head;
    }

    private static void addEdgeMenu(Scanner scanner) {
        System.out.print("Enter Source Zone: ");
        String src = scanner.nextLine().trim();
        System.out.print("Enter Destination Zone: ");
        String dest = scanner.nextLine().trim();

        int u = getZoneIndex(src);
        int v = getZoneIndex(dest);

        if (u == -1 || v == -1) {
            System.out.println("Error: One or both zones do not exist.");
            return;
        }

        if (u == v) {
            System.out.println("Error: Cannot create self-loop road.");
            return;
        }

        // Check if edge already exists
        if (hasEdge(u, v)) {
            System.out.println("Road already exists between " + src + " and " + dest);
            return;
        }

        // Add bidirectional edge
        addEdge(u, v);
        System.out.println("Road created successfully between " + zones[u] + " and " + zones[v]);
    }

    private static void addEdge(int u, int v) {
        AdjNode n1 = new AdjNode(v);
        n1.next = adj[u];
        adj[u] = n1;

        AdjNode n2 = new AdjNode(u);
        n2.next = adj[v];
        adj[v] = n2;
    }

    private static boolean hasEdge(int u, int v) {
        AdjNode curr = adj[u];
        while (curr != null) {
            if (curr.vertexIdx == v) return true;
            curr = curr.next;
        }
        return false;
    }

    private static void removeEdgeMenu(Scanner scanner) {
        System.out.print("Enter Source Zone: ");
        String src = scanner.nextLine().trim();
        System.out.print("Enter Destination Zone: ");
        String dest = scanner.nextLine().trim();

        int u = getZoneIndex(src);
        int v = getZoneIndex(dest);

        if (u == -1 || v == -1) {
            System.out.println("Error: One or both zones do not exist.");
            return;
        }

        if (!hasEdge(u, v)) {
            System.out.println("No road exists between " + src + " and " + dest);
            return;
        }

        adj[u] = removeEdgeFromList(adj[u], v);
        adj[v] = removeEdgeFromList(adj[v], u);
        System.out.println("Road removed successfully between " + zones[u] + " and " + zones[v]);
    }

    private static void displayGraph() {
        System.out.println("\n--- Delivery Network Connections ---");
        if (zoneCount == 0) {
            System.out.println("Graph is empty.");
            return;
        }
        for (int i = 0; i < zoneCount; i++) {
            System.out.print(zones[i] + " -> [");
            AdjNode curr = adj[i];
            while (curr != null) {
                System.out.print(zones[curr.vertexIdx] + (curr.next == null ? "" : ", "));
                curr = curr.next;
            }
            System.out.println("]");
        }
    }

    private static void bfsMenu(Scanner scanner) {
        System.out.print("Enter Starting Zone: ");
        String startZone = scanner.nextLine().trim();
        int start = getZoneIndex(startZone);
        if (start == -1) {
            System.out.println("Error: Zone not found.");
            return;
        }

        System.out.println("\n--- Breadth First Search (BFS) Traversal ---");
        boolean[] visited = new boolean[zoneCount];
        int[] queue = new int[zoneCount];
        int head = 0, tail = 0;

        queue[tail++] = start;
        visited[start] = true;

        while (head < tail) {
            int u = queue[head++];
            System.out.print(zones[u] + " -> ");

            AdjNode curr = adj[u];
            while (curr != null) {
                if (!visited[curr.vertexIdx]) {
                    visited[curr.vertexIdx] = true;
                    queue[tail++] = curr.vertexIdx;
                }
                curr = curr.next;
            }
        }
        System.out.println("END");
    }

    private static void dfsMenu(Scanner scanner) {
        System.out.print("Enter Starting Zone: ");
        String startZone = scanner.nextLine().trim();
        int start = getZoneIndex(startZone);
        if (start == -1) {
            System.out.println("Error: Zone not found.");
            return;
        }

        System.out.println("\n--- Depth First Search (DFS) Traversal ---");
        boolean[] visited = new boolean[zoneCount];
        dfsRecursive(start, visited);
        System.out.println("END");
    }

    private static void dfsRecursive(int u, boolean[] visited) {
        visited[u] = true;
        System.out.print(zones[u] + " -> ");
        AdjNode curr = adj[u];
        while (curr != null) {
            if (!visited[curr.vertexIdx]) {
                dfsRecursive(curr.vertexIdx, visited);
            }
            curr = curr.next;
        }
    }

    private static void checkConnectivity() {
        if (zoneCount == 0) {
            System.out.println("Graph is empty (Disconnected).");
            return;
        }
        boolean[] visited = new boolean[zoneCount];
        dfsRecursiveCount(0, visited);

        boolean connected = true;
        for (int i = 0; i < zoneCount; i++) {
            if (!visited[i]) {
                connected = false;
                break;
            }
        }

        if (connected) {
            System.out.println("Connectivity Status: CONNECTED. All zones are reachable from each other.");
        } else {
            System.out.println("Connectivity Status: DISCONNECTED. Some delivery zones cannot be reached.");
        }
    }

    private static void dfsRecursiveCount(int u, boolean[] visited) {
        visited[u] = true;
        AdjNode curr = adj[u];
        while (curr != null) {
            if (!visited[curr.vertexIdx]) {
                dfsRecursiveCount(curr.vertexIdx, visited);
            }
            curr = curr.next;
        }
    }

    private static void findConnectedComponents() {
        System.out.println("\n--- Connected Components in Network ---");
        boolean[] visited = new boolean[zoneCount];
        int count = 0;
        for (int i = 0; i < zoneCount; i++) {
            if (!visited[i]) {
                count++;
                System.out.print("Component " + count + ": [");
                dfsPrintComponent(i, visited);
                System.out.println("]");
            }
        }
        System.out.println("Total Connected Components: " + count);
    }

    private static void dfsPrintComponent(int u, boolean[] visited) {
        visited[u] = true;
        System.out.print(zones[u] + " ");
        AdjNode curr = adj[u];
        while (curr != null) {
            if (!visited[curr.vertexIdx]) {
                dfsPrintComponent(curr.vertexIdx, visited);
            }
            curr = curr.next;
        }
    }

    private static void loadDemoData() {
        // Reset count and arrays
        zoneCount = 0;
        for (int i = 0; i < MAX_ZONES; i++) {
            zones[i] = null;
            adj[i] = null;
        }

        // Add 7 delivery zones in Delhi-NCR
        String[] demoZones = {
            "Connaught Place", // 0
            "Karol Bagh",      // 1
            "Saket",           // 2
            "Vasant Kunj",     // 3
            "Rajouri Garden",  // 4
            "Noida Sector 62", // 5 (Disconnected from Delhi components in demo)
            "Indirapuram"      // 6 (Connected only to Noida Sector 62)
        };

        for (String z : demoZones) {
            zones[zoneCount] = z;
            zoneCount++;
        }

        // Add Delhi roads (Component 1)
        addEdge(0, 1); // CP - Karol Bagh
        addEdge(0, 2); // CP - Saket
        addEdge(2, 3); // Saket - Vasant Kunj
        addEdge(1, 4); // Karol Bagh - Rajouri Garden
        addEdge(0, 4); // CP - Rajouri Garden

        // Add UP roads (Component 2)
        addEdge(5, 6); // Noida Sec 62 - Indirapuram

        System.out.println("Demo Delhi-NCR delivery network loaded (Delhi and Noida/UP components).");
        displayGraph();
    }
}
