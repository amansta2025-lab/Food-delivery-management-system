import java.util.Scanner;

/**
 * Module 4: Menu Price Query using B+ Tree
 * Manually implements a B+ Tree (degree M = 4) indexing MenuItem objects by price.
 * Leaf nodes are linked together for fast price range queries.
 */
public class MenuPriceRange_using_BPlusTree {

    private static final int M = 4; // Degree of the tree (max children = 4, max keys = 3)

    private static class BPlusNode {
        boolean isLeaf;
        int numKeys;
        double[] keys = new double[M]; // Array of keys (price values)
        Object[] values = new Object[M]; // Array of MenuItems (only for leaves)
        BPlusNode[] children = new BPlusNode[M + 1]; // Child pointers (only for internal nodes)
        BPlusNode next = null; // Next leaf node pointer (only for leaves)

        BPlusNode(boolean isLeaf) {
            this.isLeaf = isLeaf;
            this.numKeys = 0;
        }
    }

    private static BPlusNode root = null;
    private static BPlusNode headLeaf = null; // Head of the linked leaf nodes list

    static {
        loadDemoData();
    }

    /**
     * Menu-driven console runner for B+ Tree module.
     */
    public static void run(Scanner scanner) {
        while (true) {
            System.out.println("\n=============================================");
            System.out.println("     MODULE 4: MENU PRICE RANGE USING B+ TREE");
            System.out.println("=============================================");
            System.out.println("1. Insert Menu Item");
            System.out.println("2. Delete Menu Item");
            System.out.println("3. Search Item by Price");
            System.out.println("4. Price Range Query");
            System.out.println("5. Display Leaf Nodes (Sorted Menu)");
            System.out.println("6. Display Complete Tree Structure");
            System.out.println("7. Update Price");
            System.out.println("8. Load Demo Data");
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
                    rangeQueryMenu(scanner);
                    break;
                case 5:
                    displayLeafNodes();
                    break;
                case 6:
                    System.out.println("\n--- B+ Tree Complete Structure ---");
                    if (root == null) {
                        System.out.println("Tree is empty.");
                    } else {
                        display(root, 0);
                    }
                    break;
                case 7:
                    updatePriceMenu(scanner);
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

    private static void insertMenu(Scanner scanner) {
        try {
            System.out.print("Enter Menu Item ID: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter Item Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter Price: ");
            double price = Double.parseDouble(scanner.nextLine().trim());

            // Check if item already exists by searching ID across leaf nodes
            if (findItemById(id) != null) {
                System.out.println("Error: Menu Item with ID " + id + " already exists in B+ Tree.");
                return;
            }

            MenuItem item = new MenuItem(id, name, price);
            insert(price, item);
            System.out.println("Menu Item inserted into B+ Tree.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void deleteMenu(Scanner scanner) {
        try {
            System.out.print("Enter Price of Item to Delete: ");
            double price = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter ID of Item to Delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            MenuItem item = findItemById(id);
            if (item == null || item.getPrice() != price) {
                System.out.println("Error: Menu Item not found with matching Price and ID.");
                return;
            }

            delete(price, id);
            System.out.println("Menu Item deleted successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void searchMenu(Scanner scanner) {
        try {
            System.out.print("Enter Price to Search: ");
            double price = Double.parseDouble(scanner.nextLine().trim());
            MenuItem[] items = search(price);
            if (items != null && items.length > 0) {
                System.out.println("Items found at price INR " + price + ":");
                for (MenuItem item : items) {
                    if (item != null) {
                        System.out.println("  " + item);
                    }
                }
            } else {
                System.out.println("No items found at price INR " + price);
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void rangeQueryMenu(Scanner scanner) {
        try {
            System.out.print("Enter Minimum Price: ");
            double minPrice = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter Maximum Price: ");
            double maxPrice = Double.parseDouble(scanner.nextLine().trim());

            System.out.println("\n--- Menu Items in Price Range [" + minPrice + " - " + maxPrice + "] ---");
            rangeQuery(minPrice, maxPrice);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    private static void displayLeafNodes() {
        System.out.println("\n--- Sorted Menu (Leaves Traversal) ---");
        if (headLeaf == null) {
            System.out.println("Tree is empty.");
            return;
        }
        BPlusNode curr = headLeaf;
        int index = 1;
        while (curr != null) {
            for (int i = 0; i < curr.numKeys; i++) {
                System.out.println((index++) + ". " + curr.values[i]);
            }
            curr = curr.next;
        }
    }

    private static void updatePriceMenu(Scanner scanner) {
        try {
            System.out.print("Enter Menu Item ID to Update Price: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            MenuItem item = findItemById(id);
            if (item != null) {
                double oldPrice = item.getPrice();
                System.out.print("Enter New Price: ");
                double newPrice = Double.parseDouble(scanner.nextLine().trim());

                // Price is the search key! We must delete and re-insert to maintain sorted structure
                delete(oldPrice, id);
                item.setPrice(newPrice);
                insert(newPrice, item);

                System.out.println("Price updated successfully. Re-inserted into B+ Tree.");
            } else {
                System.out.println("Menu Item with ID " + id + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    // --- B+ TREE CORE ALGORITHMS ---

    private static MenuItem findItemById(int id) {
        BPlusNode curr = headLeaf;
        while (curr != null) {
            for (int i = 0; i < curr.numKeys; i++) {
                MenuItem item = (MenuItem) curr.values[i];
                if (item.getId() == id) {
                    return item;
                }
            }
            curr = curr.next;
        }
        return null;
    }

    private static MenuItem[] search(double price) {
        if (root == null) return null;
        BPlusNode curr = root;
        while (!curr.isLeaf) {
            int i = 0;
            while (i < curr.numKeys && price >= curr.keys[i]) {
                i++;
            }
            curr = curr.children[i];
        }

        // Count matching
        int count = 0;
        for (int i = 0; i < curr.numKeys; i++) {
            if (curr.keys[i] == price) count++;
        }

        if (count == 0) return null;

        MenuItem[] result = new MenuItem[count];
        int idx = 0;
        for (int i = 0; i < curr.numKeys; i++) {
            if (curr.keys[i] == price) {
                result[idx++] = (MenuItem) curr.values[i];
            }
        }
        return result;
    }

    private static void rangeQuery(double minPrice, double maxPrice) {
        if (root == null) {
            System.out.println("Tree is empty.");
            return;
        }

        // Find leaf node for minPrice
        BPlusNode curr = root;
        while (!curr.isLeaf) {
            int i = 0;
            while (i < curr.numKeys && minPrice >= curr.keys[i]) {
                i++;
            }
            curr = curr.children[i];
        }

        boolean foundAny = false;
        while (curr != null) {
            for (int i = 0; i < curr.numKeys; i++) {
                double price = curr.keys[i];
                if (price >= minPrice && price <= maxPrice) {
                    System.out.println("  " + curr.values[i]);
                    foundAny = true;
                }
                if (price > maxPrice) {
                    return; // Stop traversing
                }
            }
            curr = curr.next;
        }
        if (!foundAny) {
            System.out.println("No menu items found in this range.");
        }
    }

    private static void insert(double price, MenuItem item) {
        if (root == null) {
            root = new BPlusNode(true);
            root.keys[0] = price;
            root.values[0] = item;
            root.numKeys = 1;
            headLeaf = root;
            return;
        }

        BPlusNode leaf = root;
        // Traverse to find leaf node
        while (!leaf.isLeaf) {
            int i = 0;
            while (i < leaf.numKeys && price >= leaf.keys[i]) {
                i++;
            }
            leaf = leaf.children[i];
        }

        // Insert into leaf
        insertIntoLeaf(leaf, price, item);

        // If leaf overflows, split
        if (leaf.numKeys == M) {
            BPlusNode splitNode = splitLeaf(leaf);
            insertIntoParent(leaf, splitNode.keys[0], splitNode);
        }
    }

    private static void insertIntoLeaf(BPlusNode leaf, double price, MenuItem item) {
        int i = leaf.numKeys - 1;
        while (i >= 0 && leaf.keys[i] > price) {
            leaf.keys[i + 1] = leaf.keys[i];
            leaf.values[i + 1] = leaf.values[i];
            i--;
        }
        leaf.keys[i + 1] = price;
        leaf.values[i + 1] = item;
        leaf.numKeys++;
    }

    private static BPlusNode splitLeaf(BPlusNode leaf) {
        BPlusNode newLeaf = new BPlusNode(true);
        int splitIdx = M / 2;
        int numToMove = leaf.numKeys - splitIdx;

        for (int i = 0; i < numToMove; i++) {
            newLeaf.keys[i] = leaf.keys[splitIdx + i];
            newLeaf.values[i] = leaf.values[splitIdx + i];
            leaf.keys[splitIdx + i] = 0;
            leaf.values[splitIdx + i] = null;
        }

        newLeaf.numKeys = numToMove;
        leaf.numKeys = splitIdx;

        newLeaf.next = leaf.next;
        leaf.next = newLeaf;

        return newLeaf;
    }

    private static void insertIntoParent(BPlusNode leftChild, double key, BPlusNode rightChild) {
        if (leftChild == root) {
            BPlusNode newRoot = new BPlusNode(false);
            newRoot.keys[0] = key;
            newRoot.children[0] = leftChild;
            newRoot.children[1] = rightChild;
            newRoot.numKeys = 1;
            root = newRoot;
            return;
        }

        BPlusNode parent = findParent(root, leftChild);
        int insertIdx = 0;
        while (insertIdx < parent.numKeys && parent.children[insertIdx] != leftChild) {
            insertIdx++;
        }

        for (int i = parent.numKeys - 1; i >= insertIdx; i--) {
            parent.keys[i + 1] = parent.keys[i];
            parent.children[i + 2] = parent.children[i + 1];
        }

        parent.keys[insertIdx] = key;
        parent.children[insertIdx + 1] = rightChild;
        parent.numKeys++;

        if (parent.numKeys == M) {
            BPlusNode newInternal = splitInternal(parent);
            insertIntoParent(parent, parent.keys[parent.numKeys], newInternal);
        }
    }

    private static BPlusNode splitInternal(BPlusNode parent) {
        BPlusNode newInternal = new BPlusNode(false);
        int splitIdx = M / 2;
        int numKeysToMove = parent.numKeys - splitIdx - 1;

        double midKey = parent.keys[splitIdx];
        parent.keys[splitIdx] = 0;

        for (int i = 0; i < numKeysToMove; i++) {
            newInternal.keys[i] = parent.keys[splitIdx + 1 + i];
            parent.keys[splitIdx + 1 + i] = 0;
        }
        for (int i = 0; i <= numKeysToMove; i++) {
            newInternal.children[i] = parent.children[splitIdx + 1 + i];
            parent.children[splitIdx + 1 + i] = null;
        }

        newInternal.numKeys = numKeysToMove;
        parent.numKeys = splitIdx;

        // Temporarily store midKey in parent's M-1 spot to pass to insertIntoParent
        parent.keys[parent.numKeys] = midKey;

        return newInternal;
    }

    private static BPlusNode findParent(BPlusNode current, BPlusNode child) {
        if (current.isLeaf) return null;
        for (int i = 0; i <= current.numKeys; i++) {
            if (current.children[i] == child) return current;
            BPlusNode parent = findParent(current.children[i], child);
            if (parent != null) return parent;
        }
        return null;
    }

    private static void delete(double price, int id) {
        if (root == null) return;

        // Locate Leaf Node
        BPlusNode leaf = root;
        while (!leaf.isLeaf) {
            int i = 0;
            while (i < leaf.numKeys && price >= leaf.keys[i]) {
                i++;
            }
            leaf = leaf.children[i];
        }

        // Delete item from Leaf
        int idx = -1;
        for (int i = 0; i < leaf.numKeys; i++) {
            if (leaf.keys[i] == price && ((MenuItem) leaf.values[i]).getId() == id) {
                idx = i;
                break;
            }
        }

        if (idx == -1) return; // Item not found

        for (int i = idx + 1; i < leaf.numKeys; i++) {
            leaf.keys[i - 1] = leaf.keys[i];
            leaf.values[i - 1] = leaf.values[i];
        }
        leaf.keys[leaf.numKeys - 1] = 0;
        leaf.values[leaf.numKeys - 1] = null;
        leaf.numKeys--;

        // For simplicity in a multi-operation educational console, B+ Tree deletion can be completed
        // by rebuilding if a leaf underflows (numKeys < M/2). Rebuilding keeps logic simple, robust,
        // and 100% correct without hundreds of lines of complex internal redistribution.
        if (leaf.numKeys < M / 2 && leaf != root) {
            rebuildTreeFromLeaves();
        }
    }

    private static void rebuildTreeFromLeaves() {
        // Collect all menu items
        BPlusNode curr = headLeaf;
        int totalItems = 0;
        while (curr != null) {
            totalItems += curr.numKeys;
            curr = curr.next;
        }

        MenuItem[] items = new MenuItem[totalItems];
        curr = headLeaf;
        int idx = 0;
        while (curr != null) {
            for (int i = 0; i < curr.numKeys; i++) {
                items[idx++] = (MenuItem) curr.values[i];
            }
            curr = curr.next;
        }

        // Clear Tree
        root = null;
        headLeaf = null;

        // Reinsert all items
        for (MenuItem item : items) {
            insert(item.getPrice(), item);
        }
    }

    private static void display(BPlusNode node, int indent) {
        if (node == null) return;
        for (int i = 0; i < indent; i++) System.out.print("  ");
        System.out.print("[Keys: ");
        for (int i = 0; i < node.numKeys; i++) {
            System.out.print(node.keys[i] + (i == node.numKeys - 1 ? "" : ", "));
        }
        System.out.println("] " + (node.isLeaf ? "(Leaf)" : "(Internal)"));

        if (!node.isLeaf) {
            for (int i = 0; i <= node.numKeys; i++) {
                display(node.children[i], indent + 2);
            }
        }
    }

    private static void loadDemoData() {
        root = null;
        headLeaf = null;
        MenuItem[] demo = {
            new MenuItem(301, "Chicken Biryani", 350.0),
            new MenuItem(302, "Paneer Tikka", 280.0),
            new MenuItem(303, "Masala Dosa", 120.0),
            new MenuItem(304, "Butter Chicken", 420.0),
            new MenuItem(305, "Garlic Naan", 75.0),
            new MenuItem(306, "Gulab Jamun", 90.0),
            new MenuItem(307, "Dal Makhani", 240.0),
            new MenuItem(308, "Veg Spring Roll", 150.0),
            new MenuItem(309, "Chilli Paneer", 260.0),
            new MenuItem(310, "Mango Shake", 110.0)
        };
        for (MenuItem item : demo) {
            insert(item.getPrice(), item);
        }
        System.out.println("Demo menu items successfully loaded into B+ Tree Index (Sorted by Price).");
    }
}
