import java.util.Scanner;

/**
 * Module 3: Menu Index using B Tree
 * Manually implements a B-Tree (degree T = 3) of MenuItem nodes indexed by ID.
 */
public class MenuIndex_using_BTree {

    private static final int T = 3; // Minimum degree (defines node sizes)

    private static class BTreeNode {
        int n; // Number of keys currently stored
        MenuItem[] keys = new MenuItem[2 * T - 1]; // Array of keys
        BTreeNode[] children = new BTreeNode[2 * T]; // Array of child pointers
        boolean isLeaf; // True if node is leaf

        BTreeNode(boolean isLeaf) {
            this.isLeaf = isLeaf;
            this.n = 0;
        }
    }

    private static BTreeNode root = null;

    static {
        loadDemoData();
    }

    /**
     * Menu-driven console runner for B-Tree module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("     MODULE 3: MENU INDEX USING B TREE");
            System.out.println("=============================================");
            System.out.println("1. Insert Menu Item");
            System.out.println("2. Delete Menu Item");
            System.out.println("3. Search Menu Item");
            System.out.println("4. Update Price");
            System.out.println("5. Display Tree Structure");
            System.out.println("6. Count Items");
            System.out.println("7. Load Demo Data");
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
                    System.out.println("\n--- B-Tree Visual Structure ---");
                    if (root == null) {
                        System.out.println("Tree is empty.");
                    } else {
                        display(root, 0);
                    }
                    break;
                case 6:
                    System.out.println("Total Menu Items: " + countNodes(root));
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

    private static void insertMenu(Scanner scanner) {
        try {
            System.out.print("Enter Menu Item ID: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (search(root, id) != null) {
                System.out.println("Error: Menu Item with ID " + id + " already exists.");
                return;
            }
            System.out.print("Enter Item Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter Price (INR): ");
            double price = Double.parseDouble(scanner.nextLine().trim());

            MenuItem item = new MenuItem(id, name, price);
            insert(item);
            System.out.println("Menu Item inserted successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void searchMenu(Scanner scanner) {
        try {
            System.out.print("Enter Menu Item ID to Search: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            MenuItem item = search(root, id);
            if (item != null) {
                System.out.println("Found: " + item);
            } else {
                System.out.println("Menu Item with ID " + id + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void deleteMenu(Scanner scanner) {
        try {
            System.out.print("Enter Menu Item ID to Delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (search(root, id) == null) {
                System.out.println("Menu Item with ID " + id + " not found.");
                return;
            }
            delete(id);
            System.out.println("Menu Item deleted successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void updateMenu(Scanner scanner) {
        try {
            System.out.print("Enter Menu Item ID to Update Price: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            MenuItem item = search(root, id);
            if (item != null) {
                System.out.print("Enter New Price (INR): ");
                double price = Double.parseDouble(scanner.nextLine().trim());
                item.setPrice(price);
                System.out.println("Price updated successfully. New details: " + item);
            } else {
                System.out.println("Menu Item with ID " + id + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    // --- B-TREE ALGORITHM IMPLEMENTATION ---

    private static MenuItem search(BTreeNode node, int id) {
        if (node == null) return null;

        int i = 0;
        while (i < node.n && id > node.keys[i].getId()) {
            i++;
        }

        if (i < node.n && id == node.keys[i].getId()) {
            return node.keys[i];
        }

        if (node.isLeaf) {
            return null;
        }

        return search(node.children[i], id);
    }

    private static void insert(MenuItem key) {
        if (root == null) {
            root = new BTreeNode(true);
            root.keys[0] = key;
            root.n = 1;
            return;
        }

        // If root is full, then tree grows in height
        if (root.n == 2 * T - 1) {
            BTreeNode s = new BTreeNode(false);
            s.children[0] = root;
            splitChild(s, 0, root);

            // New root s has two children. Determine which of the two children will have the new key
            int i = 0;
            if (key.getId() > s.keys[0].getId()) {
                i++;
            }
            insertNonFull(s.children[i], key);
            root = s;
        } else {
            insertNonFull(root, key);
        }
    }

    private static void insertNonFull(BTreeNode node, MenuItem key) {
        int i = node.n - 1;

        if (node.isLeaf) {
            // Shift all keys to insert
            while (i >= 0 && key.getId() < node.keys[i].getId()) {
                node.keys[i + 1] = node.keys[i];
                i--;
            }
            node.keys[i + 1] = key;
            node.n = node.n + 1;
        } else {
            // Find child which is going to have the new key
            while (i >= 0 && key.getId() < node.keys[i].getId()) {
                i--;
            }
            i++;

            if (node.children[i].n == 2 * T - 1) {
                splitChild(node, i, node.children[i]);
                if (key.getId() > node.keys[i].getId()) {
                    i++;
                }
            }
            insertNonFull(node.children[i], key);
        }
    }

    private static void splitChild(BTreeNode parent, int idx, BTreeNode fullChild) {
        // Create new node which stores (T-1) keys of fullChild
        BTreeNode z = new BTreeNode(fullChild.isLeaf);
        z.n = T - 1;

        // Copy the last (T-1) keys of fullChild to z
        for (int j = 0; j < T - 1; j++) {
            z.keys[j] = fullChild.keys[j + T];
            fullChild.keys[j + T] = null;
        }

        // Copy the last T children of fullChild to z
        if (!fullChild.isLeaf) {
            for (int j = 0; j < T; j++) {
                z.children[j] = fullChild.children[j + T];
                fullChild.children[j + T] = null;
            }
        }

        fullChild.n = T - 1;

        // Shift parent children
        for (int j = parent.n; j >= idx + 1; j--) {
            parent.children[j + 1] = parent.children[j];
        }
        parent.children[idx + 1] = z;

        // Shift parent keys
        for (int j = parent.n - 1; j >= idx; j--) {
            parent.keys[j + 1] = parent.keys[j];
        }
        parent.keys[idx] = fullChild.keys[T - 1];
        fullChild.keys[T - 1] = null;

        parent.n = parent.n + 1;
    }

    private static void delete(int id) {
        if (root == null) return;

        delete(root, id);

        // If root has 0 keys, set its first child as new root (if has children), otherwise set root to null
        if (root.n == 0) {
            if (root.isLeaf) {
                root = null;
            } else {
                root = root.children[0];
            }
        }
    }

    private static void delete(BTreeNode node, int id) {
        int idx = 0;
        while (idx < node.n && id > node.keys[idx].getId()) {
            idx++;
        }

        // Case 1: Key is in this node
        if (idx < node.n && id == node.keys[idx].getId()) {
            if (node.isLeaf) {
                // Shift keys to remove the element
                for (int i = idx + 1; i < node.n; i++) {
                    node.keys[i - 1] = node.keys[i];
                }
                node.keys[node.n - 1] = null;
                node.n--;
            } else {
                deleteInternal(node, idx);
            }
        } else {
            // Case 2: Key is not in this node (it must be in children[idx])
            if (node.isLeaf) {
                return; // Key not in tree
            }

            boolean isLast = (idx == node.n);

            // If the child where key is expected has less than T keys, fill it
            if (node.children[idx].n < T) {
                fill(node, idx);
            }

            // If the last child has been merged, it must have merged with the previous child,
            // so we recurse on the (idx-1)-th child. Else we recurse on the idx-th child.
            if (isLast && idx > node.n) {
                delete(node.children[idx - 1], id);
            } else {
                delete(node.children[idx], id);
            }
        }
    }

    private static void deleteInternal(BTreeNode node, int idx) {
        MenuItem k = node.keys[idx];

        // Case 2a: If child node preceding key k has at least T keys, find predecessor
        if (node.children[idx].n >= T) {
            MenuItem pred = getPredecessor(node.children[idx]);
            node.keys[idx] = pred;
            delete(node.children[idx], pred.getId());
        }
        // Case 2b: If child node succeeding key k has at least T keys, find successor
        else if (node.children[idx + 1].n >= T) {
            MenuItem succ = getSuccessor(node.children[idx + 1]);
            node.keys[idx] = succ;
            delete(node.children[idx + 1], succ.getId());
        }
        // Case 2c: If both children preceding/succeeding k have < T keys, merge them
        else {
            merge(node, idx);
            delete(node.children[idx], k.getId());
        }
    }

    private static MenuItem getPredecessor(BTreeNode node) {
        BTreeNode cur = node;
        while (!cur.isLeaf) {
            cur = cur.children[cur.n];
        }
        return cur.keys[cur.n - 1];
    }

    private static MenuItem getSuccessor(BTreeNode node) {
        BTreeNode cur = node;
        while (!cur.isLeaf) {
            cur = cur.children[0];
        }
        return cur.keys[0];
    }

    private static void fill(BTreeNode node, int idx) {
        // If predecessor child has > T-1 keys, borrow from it
        if (idx != 0 && node.children[idx - 1].n >= T) {
            borrowFromPrev(node, idx);
        }
        // If successor child has > T-1 keys, borrow from it
        else if (idx != node.n && node.children[idx + 1].n >= T) {
            borrowFromNext(node, idx);
        }
        // Otherwise, merge child with its sibling
        else {
            if (idx != node.n) {
                merge(node, idx);
            } else {
                merge(node, idx - 1);
            }
        }
    }

    private static void borrowFromPrev(BTreeNode node, int idx) {
        BTreeNode child = node.children[idx];
        BTreeNode sibling = node.children[idx - 1];

        // Shift child keys and children
        for (int i = child.n - 1; i >= 0; i--) {
            child.keys[i + 1] = child.keys[i];
        }
        if (!child.isLeaf) {
            for (int i = child.n; i >= 0; i--) {
                child.children[i + 1] = child.children[i];
            }
        }

        // Insert parent key in child
        child.keys[0] = node.keys[idx - 1];

        // Insert sibling's last child as child's first child
        if (!child.isLeaf) {
            child.children[0] = sibling.children[sibling.n];
            sibling.children[sibling.n] = null;
        }

        // Move last key of sibling to parent
        node.keys[idx - 1] = sibling.keys[sibling.n - 1];
        sibling.keys[sibling.n - 1] = null;

        child.n++;
        sibling.n--;
    }

    private static void borrowFromNext(BTreeNode node, int idx) {
        BTreeNode child = node.children[idx];
        BTreeNode sibling = node.children[idx + 1];

        // Parent key is inserted at child's end
        child.keys[child.n] = node.keys[idx];

        // Sibling's first child is inserted at child's end
        if (!child.isLeaf) {
            child.children[child.n + 1] = sibling.children[0];
            // Shift sibling's children
            for (int i = 1; i <= sibling.n; i++) {
                sibling.children[i - 1] = sibling.children[i];
            }
            sibling.children[sibling.n] = null;
        }

        // Sibling's first key is moved to parent
        node.keys[idx] = sibling.keys[0];

        // Shift sibling keys
        for (int i = 1; i < sibling.n; i++) {
            sibling.keys[i - 1] = sibling.keys[i];
        }
        sibling.keys[sibling.n - 1] = null;

        child.n++;
        sibling.n--;
    }

    private static void merge(BTreeNode node, int idx) {
        BTreeNode child = node.children[idx];
        BTreeNode sibling = node.children[idx + 1];

        // Pull parent key to child
        child.keys[T - 1] = node.keys[idx];

        // Copy keys from sibling
        for (int i = 0; i < sibling.n; i++) {
            child.keys[i + T] = sibling.keys[i];
        }

        // Copy children pointers from sibling
        if (!child.isLeaf) {
            for (int i = 0; i <= sibling.n; i++) {
                child.children[i + T] = sibling.children[i];
            }
        }

        // Shift parent keys and children
        for (int i = idx + 1; i < node.n; i++) {
            node.keys[i - 1] = node.keys[i];
        }
        node.keys[node.n - 1] = null;

        for (int i = idx + 2; i <= node.n; i++) {
            node.children[i - 1] = node.children[i];
        }
        node.children[node.n] = null;

        child.n += sibling.n + 1;
        node.n--;
    }

    private static void display(BTreeNode node, int indent) {
        if (node == null) return;

        // Print node details
        for (int i = 0; i < indent; i++) System.out.print("  ");
        System.out.print("[Keys: ");
        for (int i = 0; i < node.n; i++) {
            System.out.print(node.keys[i].getId() + (i == node.n - 1 ? "" : ", "));
        }
        System.out.println("] " + (node.isLeaf ? "(Leaf)" : "(Internal)"));

        if (!node.isLeaf) {
            for (int i = 0; i <= node.n; i++) {
                display(node.children[i], indent + 2);
            }
        }
    }

    private static int countNodes(BTreeNode node) {
        if (node == null) return 0;
        int count = node.n;
        if (!node.isLeaf) {
            for (int i = 0; i <= node.n; i++) {
                count += countNodes(node.children[i]);
            }
        }
        return count;
    }

    private static void loadDemoData() {
        root = null; // Clear existing
        MenuItem[] demo = {
            new MenuItem(301, "Chicken Biryani", 350.0),
            new MenuItem(302, "Paneer Butter Masala", 280.0),
            new MenuItem(303, "Masala Dosa", 120.0),
            new MenuItem(304, "Butter Chicken", 420.0),
            new MenuItem(305, "Garlic Naan", 75.0),
            new MenuItem(306, "Gulab Jamun (2 Pcs)", 90.0),
            new MenuItem(307, "Dal Makhani", 240.0),
            new MenuItem(308, "Veg Fried Rice", 190.0),
            new MenuItem(309, "Chilli Chicken", 320.0),
            new MenuItem(310, "Mango Lassi", 80.0)
        };
        for (MenuItem item : demo) {
            insert(item);
        }
        System.out.println("Demo menu items successfully loaded into B-Tree Index (Degree T=3).");
    }
}
