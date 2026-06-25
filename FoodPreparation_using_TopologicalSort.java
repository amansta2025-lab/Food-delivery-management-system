import java.util.Scanner;

/**
 * Module 20: Food Preparation using Topological Sort
 * Manually implements a directed dependency graph of preparation steps.
 * Performs Kahn's algorithm to generate a valid topological ordering of tasks,
 * and detects deadlock cycles in the kitchen pipeline.
 */
public class FoodPreparation_using_TopologicalSort {

    private static class DependencyNode {
        int targetIdx;
        DependencyNode next;

        DependencyNode(int targetIdx) {
            this.targetIdx = targetIdx;
            this.next = null;
        }
    }

    private static final int MAX_STEPS = 20;
    private static String[] steps = new String[MAX_STEPS];
    private static DependencyNode[] adj = new DependencyNode[MAX_STEPS];
    private static int stepCount = 0;

    /**
     * Menu-driven console runner for Topological Sort module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("     MODULE 20: FOOD PREPARATION PIPELINE");
            System.out.println("=============================================");
            System.out.println("1. Add Preparation Step");
            System.out.println("2. Delete Preparation Step");
            System.out.println("3. Add Dependency (Step A -> Step B)");
            System.out.println("4. Remove Dependency (Step A -> Step B)");
            System.out.println("5. Display Dependency Graph");
            System.out.println("6. Run Topological Sort (Generate Step Schedule)");
            System.out.println("7. Scan for Deadlocks (Cycle Detection)");
            System.out.println("8. Load Demo Pizza Preparation steps");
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
                    addStepMenu(scanner);
                    break;
                case 2:
                    deleteStepMenu(scanner);
                    break;
                case 3:
                    addDependencyMenu(scanner);
                    break;
                case 4:
                    removeDependencyMenu(scanner);
                    break;
                case 5:
                    displayGraph();
                    break;
                case 6:
                    runTopologicalSort();
                    break;
                case 7:
                    detectCycleMenu();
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

    private static int getStepIndex(String name) {
        for (int i = 0; i < stepCount; i++) {
            if (steps[i] != null && steps[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static void addStepMenu(Scanner scanner) {
        if (stepCount >= MAX_STEPS) {
            System.out.println("Error: Maximum steps limit reached.");
            return;
        }
        System.out.print("Enter Preparation Step Name: ");
        String name = scanner.nextLine().trim();
        if (getStepIndex(name) != -1) {
            System.out.println("Error: Step already exists.");
            return;
        }
        steps[stepCount] = name;
        adj[stepCount] = null;
        stepCount++;
        System.out.println("Step '" + name + "' added successfully.");
    }

    private static void deleteStepMenu(Scanner scanner) {
        System.out.print("Enter Step Name to Delete: ");
        String name = scanner.nextLine().trim();
        int idx = getStepIndex(name);
        if (idx == -1) {
            System.out.println("Error: Step not found.");
            return;
        }

        // Remove incoming edges
        for (int i = 0; i < stepCount; i++) {
            if (i != idx) {
                adj[i] = removeEdgeFromList(adj[i], idx);
            }
        }

        // Free adj list
        adj[idx] = null;

        // Shift lists
        for (int i = idx; i < stepCount - 1; i++) {
            steps[i] = steps[i + 1];
            adj[i] = adj[i + 1];
            shiftEdgeIndices(i + 1, i);
        }

        steps[stepCount - 1] = null;
        adj[stepCount - 1] = null;
        stepCount--;
        System.out.println("Step '" + name + "' removed from pipeline.");
    }

    private static void shiftEdgeIndices(int oldIdx, int newIdx) {
        for (int i = 0; i < stepCount; i++) {
            DependencyNode curr = adj[i];
            while (curr != null) {
                if (curr.targetIdx == oldIdx) {
                    curr.targetIdx = newIdx;
                } else if (curr.targetIdx > oldIdx) {
                    curr.targetIdx--;
                }
                curr = curr.next;
            }
        }
    }

    private static DependencyNode removeEdgeFromList(DependencyNode head, int target) {
        if (head == null) return null;
        if (head.targetIdx == target) return head.next;
        DependencyNode curr = head;
        while (curr.next != null && curr.next.targetIdx != target) {
            curr = curr.next;
        }
        if (curr.next != null) {
            curr.next = curr.next.next;
        }
        return head;
    }

    private static void addDependencyMenu(Scanner scanner) {
        System.out.print("Enter Precedent Step (Step A): ");
        String src = scanner.nextLine().trim();
        System.out.print("Enter Dependent Step (Step B): ");
        String dest = scanner.nextLine().trim();

        int u = getStepIndex(src);
        int v = getStepIndex(dest);

        if (u == -1 || v == -1) {
            System.out.println("Error: One or both steps do not exist.");
            return;
        }

        if (u == v) {
            System.out.println("Error: Step cannot depend on itself.");
            return;
        }

        // Check if edge exists
        DependencyNode curr = adj[u];
        while (curr != null) {
            if (curr.targetIdx == v) {
                System.out.println("Dependency already exists.");
                return;
            }
            curr = curr.next;
        }

        // Add directed edge (u -> v)
        DependencyNode n = new DependencyNode(v);
        n.next = adj[u];
        adj[u] = n;
        System.out.println("Dependency created: '" + steps[u] + "' must precede '" + steps[v] + "'");
    }

    private static void removeDependencyMenu(Scanner scanner) {
        System.out.print("Enter Precedent Step (Step A): ");
        String src = scanner.nextLine().trim();
        System.out.print("Enter Dependent Step (Step B): ");
        String dest = scanner.nextLine().trim();

        int u = getStepIndex(src);
        int v = getStepIndex(dest);

        if (u == -1 || v == -1) {
            System.out.println("Error: Steps do not exist.");
            return;
        }

        adj[u] = removeEdgeFromList(adj[u], v);
        System.out.println("Dependency removed: '" + steps[u] + "' no longer precedes '" + steps[v] + "'");
    }

    private static void displayGraph() {
        System.out.println("\n--- Food Prep Dependency Network (Step A -> Step B) ---");
        if (stepCount == 0) {
            System.out.println("Graph is empty.");
            return;
        }
        for (int i = 0; i < stepCount; i++) {
            System.out.print("  " + steps[i] + " enables => [");
            DependencyNode curr = adj[i];
            while (curr != null) {
                System.out.print(steps[curr.targetIdx] + (curr.next == null ? "" : ", "));
                curr = curr.next;
            }
            System.out.println("]");
        }
    }

    // --- topological sort logic using Kahn's algorithm ---

    private static void runTopologicalSort() {
        if (stepCount == 0) {
            System.out.println("No steps defined.");
            return;
        }

        // Calculate in-degree of all vertices
        int[] inDegree = new int[stepCount];
        for (int i = 0; i < stepCount; i++) {
            DependencyNode curr = adj[i];
            while (curr != null) {
                inDegree[curr.targetIdx]++;
                curr = curr.next;
            }
        }

        // Create a queue and enqueue vertices with in-degree 0
        int[] queue = new int[stepCount];
        int head = 0, tail = 0;

        for (int i = 0; i < stepCount; i++) {
            if (inDegree[i] == 0) {
                queue[tail++] = i;
            }
        }

        int count = 0;
        int[] order = new int[stepCount];

        while (head < tail) {
            int u = queue[head++];
            order[count++] = u;

            // Reduce in-degree of all adjacent vertices
            DependencyNode curr = adj[u];
            while (curr != null) {
                inDegree[curr.targetIdx]--;
                if (inDegree[curr.targetIdx] == 0) {
                    queue[tail++] = curr.targetIdx;
                }
                curr = curr.next;
            }
        }

        if (count < stepCount) {
            System.out.println("\n[CRITICAL WARNING]: DEADLOCK DETECTED! (Circular dependency cycle exists).");
            System.out.println("It is impossible to create a linear scheduling order.");
        } else {
            System.out.println("\n--- Optimized Preparation Schedule ---");
            for (int i = 0; i < stepCount; i++) {
                System.out.printf("  Step %02d: %s\n", (i + 1), steps[order[i]]);
            }
            System.out.println("All steps scheduled successfully.");
        }
    }

    private static void detectCycleMenu() {
        if (stepCount == 0) {
            System.out.println("No steps defined.");
            return;
        }

        int[] inDegree = new int[stepCount];
        for (int i = 0; i < stepCount; i++) {
            DependencyNode curr = adj[i];
            while (curr != null) {
                inDegree[curr.targetIdx]++;
                curr = curr.next;
            }
        }

        int[] queue = new int[stepCount];
        int head = 0, tail = 0;
        for (int i = 0; i < stepCount; i++) {
            if (inDegree[i] == 0) {
                queue[tail++] = i;
            }
        }

        int count = 0;
        while (head < tail) {
            int u = queue[head++];
            count++;
            DependencyNode curr = adj[u];
            while (curr != null) {
                inDegree[curr.targetIdx]--;
                if (inDegree[curr.targetIdx] == 0) {
                    queue[tail++] = curr.targetIdx;
                }
                curr = curr.next;
            }
        }

        if (count < stepCount) {
            System.out.println("DEADLOCK DETECTED: Yes, there is a circular cycle in dependencies.");
        } else {
            System.out.println("DEADLOCK DETECTED: No, the preparation graph is a Directed Acyclic Graph (DAG).");
        }
    }

    private static void loadDemoData() {
        stepCount = 0;
        for (int i = 0; i < MAX_STEPS; i++) {
            steps[i] = null;
            adj[i] = null;
        }

        // Add steps
        String[] demoSteps = {
            "Knead Dough",          // 0
            "Roll Pizza Base",      // 1
            "Apply Sauce & Herbs",  // 2
            "Chop Veggies",         // 3
            "Assemble Toppings",    // 4
            "Bake in Oven",         // 5
            "Slice Pizza",          // 6
            "Box & Label Package"   // 7
        };

        for (String s : demoSteps) {
            steps[stepCount++] = s;
        }

        // Add Pizza pipeline dependencies
        // Knead Dough -> Roll Base
        DependencyNode n0 = new DependencyNode(1);
        n0.next = adj[0];
        adj[0] = n0;

        // Roll Base -> Apply Sauce
        DependencyNode n1 = new DependencyNode(2);
        n1.next = adj[1];
        adj[1] = n1;

        // Chop Veggies -> Assemble Toppings
        DependencyNode n3 = new DependencyNode(4);
        n3.next = adj[3];
        adj[3] = n3;

        // Apply Sauce -> Assemble Toppings
        DependencyNode n2 = new DependencyNode(4);
        n2.next = adj[2];
        adj[2] = n2;

        // Assemble Toppings -> Bake Pizza
        DependencyNode n4 = new DependencyNode(5);
        n4.next = adj[4];
        adj[4] = n4;

        // Bake Pizza -> Slice Pizza
        DependencyNode n5 = new DependencyNode(6);
        n5.next = adj[5];
        adj[5] = n5;

        // Slice Pizza -> Box & Label
        DependencyNode n6 = new DependencyNode(7);
        n6.next = adj[6];
        adj[6] = n6;

        System.out.println("Demo Pizza preparation steps and enabling links loaded.");
        displayGraph();
    }
}
