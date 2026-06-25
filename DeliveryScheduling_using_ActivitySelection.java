import java.util.Scanner;

/**
 * Module 16: Delivery Scheduling using Activity Selection
 * Manually implements the greedy Activity Selection algorithm to schedule the maximum number
 * of compatible delivery tasks for a single delivery partner.
 */
public class DeliveryScheduling_using_ActivitySelection {

    public static class DeliveryTask {
        private String name;
        private int start; // Start time in 24-hr format (e.g., 1000 for 10:00 AM)
        private int end;   // End time in 24-hr format (e.g., 1200 for 12:00 PM)

        public DeliveryTask(String name, int start, int end) {
            this.name = name;
            this.start = start;
            this.end = end;
        }

        public String getName() {
            return name;
        }

        public int getStart() {
            return start;
        }

        public int getEnd() {
            return end;
        }

        @Override
        public String toString() {
            return String.format("Task: %-15s | Start: %04d | End: %04d", name, start, end);
        }
    }

    private static final int MAX_TASKS = 100;
    private static DeliveryTask[] tasks = new DeliveryTask[MAX_TASKS];
    private static int taskCount = 0;

    /**
     * Menu-driven console runner for Activity Selection module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("   MODULE 16: DELIVERY SCHEDULING (ACTIVITY)");
            System.out.println("=============================================");
            System.out.println("1. Add Delivery Task");
            System.out.println("2. Delete Task");
            System.out.println("3. Display All Tasks");
            System.out.println("4. Find Maximum Compatible Deliveries");
            System.out.println("5. Load Demo Tasks");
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
                    addTaskMenu(scanner);
                    break;
                case 2:
                    deleteTaskMenu(scanner);
                    break;
                case 3:
                    displayTasks("Currently Scheduled Tasks", tasks, taskCount);
                    break;
                case 4:
                    optimizeScheduling();
                    break;
                case 5:
                    loadDemoData();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void addTaskMenu(Scanner scanner) {
        if (taskCount >= MAX_TASKS) {
            System.out.println("Error: Task storage full.");
            return;
        }
        try {
            System.out.print("Enter Task Name (e.g., Deliver Saket): ");
            String name = scanner.nextLine().trim();

            System.out.print("Enter Start Time (24h format, e.g. 0900 or 1430): ");
            int start = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter End Time (24h format, e.g. 1100 or 1545): ");
            int end = Integer.parseInt(scanner.nextLine().trim());

            if (start >= end) {
                System.out.println("Error: Start time must be before end time.");
                return;
            }
            if (start < 0 || start > 2400 || end < 0 || end > 2400) {
                System.out.println("Error: Invalid time range.");
                return;
            }

            tasks[taskCount++] = new DeliveryTask(name, start, end);
            System.out.println("Delivery task added.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void deleteTaskMenu(Scanner scanner) {
        System.out.print("Enter Task Name to Delete: ");
        String name = scanner.nextLine().trim();

        int idx = -1;
        for (int i = 0; i < taskCount; i++) {
            if (tasks[i].getName().equalsIgnoreCase(name)) {
                idx = i;
                break;
            }
        }

        if (idx == -1) {
            System.out.println("Error: Task not found.");
            return;
        }

        // Shift elements
        for (int i = idx; i < taskCount - 1; i++) {
            tasks[i] = tasks[i + 1];
        }
        tasks[taskCount - 1] = null;
        taskCount--;
        System.out.println("Task deleted.");
    }

    private static void displayTasks(String title, DeliveryTask[] array, int size) {
        System.out.println("\n--- " + title + " ---");
        if (size == 0) {
            System.out.println("No tasks found.");
            return;
        }
        for (int i = 0; i < size; i++) {
            System.out.println("  " + array[i]);
        }
    }

    // --- ACTIVITY SELECTION ALGORITHM ---

    private static void optimizeScheduling() {
        if (taskCount == 0) {
            System.out.println("No tasks to schedule.");
            return;
        }

        // Step 1: Copy and Sort tasks by end time ascending (Selection Sort)
        DeliveryTask[] sorted = new DeliveryTask[taskCount];
        System.arraycopy(tasks, 0, sorted, 0, taskCount);

        for (int i = 0; i < taskCount - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < taskCount; j++) {
                if (sorted[j].getEnd() < sorted[minIdx].getEnd()) {
                    minIdx = j;
                }
            }
            DeliveryTask temp = sorted[minIdx];
            sorted[minIdx] = sorted[i];
            sorted[i] = temp;
        }

        System.out.println("\n--- Steps of Activity Selection: Sorted by End Time ---");
        for (int i = 0; i < taskCount; i++) {
            System.out.println("  " + sorted[i]);
        }

        // Step 2: Select compatible activities greedily
        System.out.println("\n--- Selected Optimal Schedule ---");
        int count = 0;

        // The first activity is always selected
        DeliveryTask lastSelected = sorted[0];
        System.out.println("  Selected: " + lastSelected);
        count++;

        for (int i = 1; i < taskCount; i++) {
            // If this activity has start time greater than or equal to the end time of
            // previously selected activity, then select it
            if (sorted[i].getStart() >= lastSelected.getEnd()) {
                System.out.println("  Selected: " + sorted[i]);
                lastSelected = sorted[i];
                count++;
            }
        }
        System.out.println("Maximum Compatible Deliveries scheduled: " + count);
    }

    private static void loadDemoData() {
        taskCount = 0;

        // Delivery slots overlap in a busy lunch rush
        tasks[taskCount++] = new DeliveryTask("Order CP-101", 1200, 1330);
        tasks[taskCount++] = new DeliveryTask("Order KarolB-2", 1230, 1300);
        tasks[taskCount++] = new DeliveryTask("Order Saket-V",  1300, 1400);
        tasks[taskCount++] = new DeliveryTask("Order VKunj-4",  1330, 1430);
        tasks[taskCount++] = new DeliveryTask("Order Rajouri-5", 1400, 1500);
        tasks[taskCount++] = new DeliveryTask("Order Noida-6",  1200, 1400);
        tasks[taskCount++] = new DeliveryTask("Order Indira-7", 1430, 1600);

        System.out.println("Demo delivery tasks loaded successfully.");
        displayTasks("Currently Scheduled Tasks", tasks, taskCount);
    }
}
