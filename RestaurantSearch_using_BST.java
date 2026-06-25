import java.util.Scanner;

/**
 * Module 1: Restaurant Search using Binary Search Tree (BST)
 * Manually implements a Binary Search Tree of Restaurant nodes ordered by ID.
 */
public class RestaurantSearch_using_BST {

    private static class BSTNode {
        Restaurant data;
        BSTNode left, right;

        BSTNode(Restaurant data) {
            this.data = data;
            this.left = this.right = null;
        }
    }

    private static BSTNode root = null;

    static {
        loadDemoData();
    }

    /**
     * Menu-driven console runner for BST module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("   MODULE 1: RESTAURANT SEARCH USING BST");
            System.out.println("=============================================");
            System.out.println("1. Insert Restaurant");
            System.out.println("2. Search Restaurant");
            System.out.println("3. Delete Restaurant");
            System.out.println("4. Update Restaurant");
            System.out.println("5. Display Inorder");
            System.out.println("6. Display Preorder");
            System.out.println("7. Display Postorder");
            System.out.println("8. Display Level Order");
            System.out.println("9. Find Minimum Restaurant ID");
            System.out.println("10. Find Maximum Restaurant ID");
            System.out.println("11. Count Restaurants");
            System.out.println("12. Tree Height");
            System.out.println("13. Check Empty");
            System.out.println("14. Load Demo Data");
            System.out.println("15. Clear Tree");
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
                    searchMenu(scanner);
                    break;
                case 3:
                    deleteMenu(scanner);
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
                    System.out.println("\n--- Level Order Traversal ---");
                    levelOrder();
                    break;
                case 9:
                    findMinMenu();
                    break;
                case 10:
                    findMaxMenu();
                    break;
                case 11:
                    System.out.println("Total Restaurants: " + countNodes(root));
                    break;
                case 12:
                    System.out.println("Tree Height: " + getHeight(root));
                    break;
                case 13:
                    System.out.println("Is BST Empty? " + (root == null ? "Yes" : "No"));
                    break;
                case 14:
                    loadDemoData();
                    break;
                case 15:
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
            System.out.print("Enter Restaurant ID: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (searchNode(root, id) != null) {
                System.out.println("Error: Restaurant with ID " + id + " already exists.");
                return;
            }
            System.out.print("Enter Restaurant Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter Cuisine: ");
            String cuisine = scanner.nextLine().trim();
            System.out.print("Enter Rating (0.0 to 5.0): ");
            double rating = Double.parseDouble(scanner.nextLine().trim());

            Restaurant rest = new Restaurant(id, name, cuisine, rating);
            root = insert(root, rest);
            System.out.println("Restaurant inserted successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void searchMenu(Scanner scanner) {
        try {
            System.out.print("Enter Restaurant ID to Search: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            BSTNode node = searchNode(root, id);
            if (node != null) {
                System.out.println("Found: " + node.data);
            } else {
                System.out.println("Restaurant with ID " + id + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void deleteMenu(Scanner scanner) {
        try {
            System.out.print("Enter Restaurant ID to Delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (searchNode(root, id) == null) {
                System.out.println("Restaurant with ID " + id + " not found.");
                return;
            }
            root = delete(root, id);
            System.out.println("Restaurant deleted successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void updateMenu(Scanner scanner) {
        try {
            System.out.print("Enter Restaurant ID to Update: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            BSTNode node = searchNode(root, id);
            if (node != null) {
                System.out.print("Enter New Name: ");
                String name = scanner.nextLine().trim();
                System.out.print("Enter New Cuisine: ");
                String cuisine = scanner.nextLine().trim();
                System.out.print("Enter New Rating (0.0 to 5.0): ");
                double rating = Double.parseDouble(scanner.nextLine().trim());

                node.data.setName(name);
                node.data.setCuisine(cuisine);
                node.data.setRating(rating);
                System.out.println("Restaurant details updated: " + node.data);
            } else {
                System.out.println("Restaurant with ID " + id + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void findMinMenu() {
        BSTNode min = getMinNode(root);
        if (min != null) {
            System.out.println("Minimum Restaurant ID Details: " + min.data);
        } else {
            System.out.println("Tree is empty.");
        }
    }

    private static void findMaxMenu() {
        BSTNode max = getMaxNode(root);
        if (max != null) {
            System.out.println("Maximum Restaurant ID Details: " + max.data);
        } else {
            System.out.println("Tree is empty.");
        }
    }

    // --- BST MANUAL ALGORITHM LOGIC ---

    private static BSTNode insert(BSTNode current, Restaurant data) {
        if (current == null) {
            return new BSTNode(data);
        }
        if (data.getId() < current.data.getId()) {
            current.left = insert(current.left, data);
        } else if (data.getId() > current.data.getId()) {
            current.right = insert(current.right, data);
        }
        return current;
    }

    private static BSTNode searchNode(BSTNode current, int id) {
        if (current == null || current.data.getId() == id) {
            return current;
        }
        if (id < current.data.getId()) {
            return searchNode(current.left, id);
        }
        return searchNode(current.right, id);
    }

    private static BSTNode delete(BSTNode current, int id) {
        if (current == null) {
            return null;
        }
        if (id < current.data.getId()) {
            current.left = delete(current.left, id);
        } else if (id > current.data.getId()) {
            current.right = delete(current.right, id);
        } else {
            // Node found, delete it
            if (current.left == null) {
                return current.right;
            } else if (current.right == null) {
                return current.left;
            }
            // Two children, find inorder successor (min in right subtree)
            BSTNode minRight = getMinNode(current.right);
            current.data = minRight.data;
            current.right = delete(current.right, minRight.data.getId());
        }
        return current;
    }

    private static BSTNode getMinNode(BSTNode node) {
        if (node == null) return null;
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private static BSTNode getMaxNode(BSTNode node) {
        if (node == null) return null;
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }

    private static void inorder(BSTNode node) {
        if (node != null) {
            inorder(node.left);
            System.out.println(node.data);
            inorder(node.right);
        }
    }

    private static void preorder(BSTNode node) {
        if (node != null) {
            System.out.println(node.data);
            preorder(node.left);
            preorder(node.right);
        }
    }

    private static void postorder(BSTNode node) {
        if (node != null) {
            postorder(node.left);
            postorder(node.right);
            System.out.println(node.data);
        }
    }

    private static void levelOrder() {
        if (root == null) {
            System.out.println("Tree is empty.");
            return;
        }
        // Manual Queue implementation using array
        BSTNode[] queue = new BSTNode[countNodes(root)];
        int head = 0, tail = 0;
        queue[tail++] = root;

        while (head < tail) {
            BSTNode current = queue[head++];
            System.out.println(current.data);
            if (current.left != null) {
                queue[tail++] = current.left;
            }
            if (current.right != null) {
                queue[tail++] = current.right;
            }
        }
    }

    private static int countNodes(BSTNode node) {
        if (node == null) return 0;
        return 1 + countNodes(node.left) + countNodes(node.right);
    }

    private static int getHeight(BSTNode node) {
        if (node == null) return -1;
        return 1 + Math.max(getHeight(node.left), getHeight(node.right));
    }

    private static void loadDemoData() {
        root = null; // Clear existing
        Restaurant[] demo = {
            new Restaurant(104, "Tunday Kababi", "Lucknowi Mughlai", 4.8),
            new Restaurant(102, "Karim's", "Old Delhi Mughlai", 4.5),
            new Restaurant(106, "Mavalli Tiffin Room (MTR)", "South Indian Veg", 4.6),
            new Restaurant(101, "Bukhara", "North Indian Grill", 4.9),
            new Restaurant(105, "Paradise Biryani", "Hyderabadi Biryani", 4.3),
            new Restaurant(103, "Brittos", "Goan Seafood", 4.1),
            new Restaurant(107, "Indian Accent", "Modern Indian", 4.9)
        };
        for (Restaurant r : demo) {
            root = insert(root, r);
        }
        System.out.println("Demo Indian restaurants loaded successfully into BST.");
    }
}
