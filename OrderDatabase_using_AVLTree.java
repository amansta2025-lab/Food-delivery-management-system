import java.util.Scanner;

/**
 * Module 2: Order Database using AVL Tree
 * Manually implements a self-balancing AVL tree of Order nodes ordered by ID.
 */
public class OrderDatabase_using_AVLTree {

    private static class AVLNode {
        Order data;
        AVLNode left, right;
        int height;

        AVLNode(Order data) {
            this.data = data;
            this.left = this.right = null;
            this.height = 1; // Leaf node height is 1
        }
    }

    private static AVLNode root = null;

    static {
        loadDemoData();
    }

    /**
     * Menu-driven console runner for AVL Tree module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("   MODULE 2: ORDER DATABASE USING AVL TREE");
            System.out.println("=============================================");
            System.out.println("1. Insert Order");
            System.out.println("2. Delete Order");
            System.out.println("3. Search Order");
            System.out.println("4. Update Order");
            System.out.println("5. Display Inorder");
            System.out.println("6. Display Preorder");
            System.out.println("7. Display Postorder");
            System.out.println("8. Show Tree Height");
            System.out.println("9. Show Root Balance Factor");
            System.out.println("10. Count Orders");
            System.out.println("11. Load Demo Data");
            System.out.println("12. Clear Tree");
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
                    insertMenu(scanner);
                    break;
                case 2:
                    deleteMenu(scanner);
                    break;
                case 3:
                    searchMenu(scanner);
                    break;
                case 4:
                    updateMenu(scanner);
                    break;
                case 5:
                    System.out.println("\n--- Inorder Traversal ---");
                    inorder(root);
                    break;
                case 6:
                    System.out.println("\n--- Preorder Traversal ---");
                    preorder(root);
                    break;
                case 7:
                    System.out.println("\n--- Postorder Traversal ---");
                    postorder(root);
                    break;
                case 8:
                    System.out.println("Tree Height: " + getHeight(root));
                    break;
                case 9:
                    System.out.println("Root Balance Factor: " + getBalanceFactor(root));
                    break;
                case 10:
                    System.out.println("Total Orders: " + countNodes(root));
                    break;
                case 11:
                    loadDemoData();
                    break;
                case 12:
                    root = null;
                    System.out.println("Tree cleared successfully.");
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void insertMenu(Scanner scanner) {
        try {
            System.out.print("Enter Order ID: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (searchNode(root, id) != null) {
                System.out.println("Error: Order with ID " + id + " already exists.");
                return;
            }
            System.out.print("Enter Customer Name: ");
            String customerName = scanner.nextLine().trim();
            System.out.print("Enter Bill Amount: ");
            double billAmount = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter Delivery Time (mins): ");
            int time = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter Expected Profit: ");
            double profit = Double.parseDouble(scanner.nextLine().trim());

            Order order = new Order(id, customerName, billAmount, time, profit);
            root = insert(root, order);
            System.out.println("Order inserted successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void deleteMenu(Scanner scanner) {
        try {
            System.out.print("Enter Order ID to Delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (searchNode(root, id) == null) {
                System.out.println("Order with ID " + id + " not found.");
                return;
            }
            root = delete(root, id);
            System.out.println("Order deleted successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void searchMenu(Scanner scanner) {
        try {
            System.out.print("Enter Order ID to Search: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            AVLNode node = searchNode(root, id);
            if (node != null) {
                System.out.println("Found: " + node.data);
                System.out.println("Node Height: " + node.height + ", Balance Factor: " + getBalanceFactor(node));
            } else {
                System.out.println("Order with ID " + id + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void updateMenu(Scanner scanner) {
        try {
            System.out.print("Enter Order ID to Update: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            AVLNode node = searchNode(root, id);
            if (node != null) {
                System.out.print("Enter New Customer Name: ");
                String customerName = scanner.nextLine().trim();
                System.out.print("Enter New Bill Amount: ");
                double billAmount = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("Enter New Delivery Time (mins): ");
                int time = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Enter New Expected Profit: ");
                double profit = Double.parseDouble(scanner.nextLine().trim());

                node.data.setCustomerName(customerName);
                node.data.setBillAmount(billAmount);
                node.data.setTime(time);
                node.data.setProfit(profit);
                System.out.println("Order updated: " + node.data);
            } else {
                System.out.println("Order with ID " + id + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    // --- AVL MANUAL ALGORITHM LOGIC ---

    private static int getHeight(AVLNode node) {
        return node == null ? 0 : node.height;
    }

    private static int getBalanceFactor(AVLNode node) {
        return node == null ? 0 : getHeight(node.left) - getHeight(node.right);
    }

    private static AVLNode rightRotate(AVLNode y) {
        System.out.println("   [AVL Rotation] Performing Right Rotation at Node ID: " + y.data.getId());
        AVLNode x = y.left;
        AVLNode T2 = x.right;

        // Perform rotation
        x.right = y;
        y.left = T2;

        // Update heights
        y.height = Math.max(getHeight(y.left), getHeight(y.right)) + 1;
        x.height = Math.max(getHeight(x.left), getHeight(x.right)) + 1;

        return x;
    }

    private static AVLNode leftRotate(AVLNode x) {
        System.out.println("   [AVL Rotation] Performing Left Rotation at Node ID: " + x.data.getId());
        AVLNode y = x.right;
        AVLNode T2 = y.left;

        // Perform rotation
        y.left = x;
        x.right = T2;

        // Update heights
        x.height = Math.max(getHeight(x.left), getHeight(x.right)) + 1;
        y.height = Math.max(getHeight(y.left), getHeight(y.right)) + 1;

        return y;
    }

    private static AVLNode insert(AVLNode node, Order data) {
        if (node == null) {
            return new AVLNode(data);
        }

        if (data.getId() < node.data.getId()) {
            node.left = insert(node.left, data);
        } else if (data.getId() > node.data.getId()) {
            node.right = insert(node.right, data);
        } else {
            return node; // Duplicate keys not allowed
        }

        // Update height of this ancestor node
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));

        // Get the balance factor to check if it became unbalanced
        int balance = getBalanceFactor(node);

        // If node becomes unbalanced, then 4 cases:

        // 1. Left Left Case
        if (balance > 1 && data.getId() < node.left.data.getId()) {
            return rightRotate(node);
        }

        // 2. Right Right Case
        if (balance < -1 && data.getId() > node.right.data.getId()) {
            return leftRotate(node);
        }

        // 3. Left Right Case
        if (balance > 1 && data.getId() > node.left.data.getId()) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        // 4. Right Left Case
        if (balance < -1 && data.getId() < node.right.data.getId()) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    private static AVLNode delete(AVLNode node, int id) {
        if (node == null) {
            return null;
        }

        if (id < node.data.getId()) {
            node.left = delete(node.left, id);
        } else if (id > node.data.getId()) {
            node.right = delete(node.right, id);
        } else {
            // Node found, delete it
            if (node.left == null || node.right == null) {
                AVLNode temp = (node.left != null) ? node.left : node.right;
                if (temp == null) {
                    node = null;
                } else {
                    node = temp; // Copy contents of non-empty child
                }
            } else {
                // Node with two children, get inorder successor (min in right subtree)
                AVLNode temp = getMinNode(node.right);
                node.data = temp.data;
                node.right = delete(node.right, temp.data.getId());
            }
        }

        if (node == null) {
            return null;
        }

        // Update height
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));

        // Check balance
        int balance = getBalanceFactor(node);

        // Balance check for delete cases:
        // Left Left
        if (balance > 1 && getBalanceFactor(node.left) >= 0) {
            return rightRotate(node);
        }
        // Left Right
        if (balance > 1 && getBalanceFactor(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        // Right Right
        if (balance < -1 && getBalanceFactor(node.right) <= 0) {
            return leftRotate(node);
        }
        // Right Left
        if (balance < -1 && getBalanceFactor(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    private static AVLNode searchNode(AVLNode current, int id) {
        if (current == null || current.data.getId() == id) {
            return current;
        }
        if (id < current.data.getId()) {
            return searchNode(current.left, id);
        }
        return searchNode(current.right, id);
    }

    private static AVLNode getMinNode(AVLNode node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private static void inorder(AVLNode node) {
        if (node != null) {
            inorder(node.left);
            System.out.println(node.data + " (Height: " + node.height + ")");
            inorder(node.right);
        }
    }

    private static void preorder(AVLNode node) {
        if (node != null) {
            System.out.println(node.data + " (Height: " + node.height + ")");
            preorder(node.left);
            preorder(node.right);
        }
    }

    private static void postorder(AVLNode node) {
        if (node != null) {
            postorder(node.left);
            postorder(node.right);
            System.out.println(node.data + " (Height: " + node.height + ")");
        }
    }

    private static int countNodes(AVLNode node) {
        if (node == null) return 0;
        return 1 + countNodes(node.left) + countNodes(node.right);
    }

    private static void loadDemoData() {
        root = null; // Clear existing
        System.out.println("\nInserting items to trigger rotations:");
        // 201 -> 202 -> 203 triggers a right rotation at 201 (since balance is 2)
        Order o1 = new Order(203, "Priya Sharma", 1200.0, 15, 200);
        Order o2 = new Order(202, "Simran Kaur", 800.0, 20, 120);
        Order o3 = new Order(201, "Amit Patel", 600.0, 12, 90);

        System.out.println("Inserting 203...");
        root = insert(root, o1);
        System.out.println("Inserting 202...");
        root = insert(root, o2);
        System.out.println("Inserting 201 (Triggers rotation)...");
        root = insert(root, o3);

        // Load the rest of the demo data
        Order[] others = {
            new Order(204, "Rohan Verma", 1500.0, 25, 300),
            new Order(206, "Arjun Kapoor", 2500.0, 35, 500),
            new Order(205, "Kabir Mehta", 950.0, 10, 150),
            new Order(207, "Neil Sen", 1800.0, 30, 350)
        };
        for (Order o : others) {
            System.out.println("Inserting " + o.getId() + "...");
            root = insert(root, o);
        }
        System.out.println("Demo orders loaded successfully into AVL tree.");
    }
}
