import java.util.Scanner;

/**
 * Main Dashboard for the FoodChain system.
 * Connects all 20 modules containing specific custom Data Structures and Algorithms.
 */
public class MainFoodChainDashboard {

    /**
     * Main entry point of the entire FoodChain console application.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n====================================================");
            System.out.println("     FOODCHAIN SMART DELIVERY MANAGEMENT SYSTEM     ");
            System.out.println("====================================================");
            System.out.println("1. Restaurant Search (BST)");
            System.out.println("2. Order Database (AVL)");
            System.out.println("3. Menu Index (B Tree)");
            System.out.println("4. Price Range (B+ Tree)");
            System.out.println("5. Order Analytics (Segment Tree)");
            System.out.println("6. Order Statistics (Fenwick Tree)");
            System.out.println("7. Delivery Network (BFS DFS)");
            System.out.println("8. Delivery Hub Optimization (MST)");
            System.out.println("9. Fastest Delivery Route (Dijkstra)");
            System.out.println("10. Dynamic Route Cost (Bellman Ford)");
            System.out.println("11. Route Optimization (Floyd Warshall)");
            System.out.println("12. Sort Orders (Merge Sort)");
            System.out.println("13. Restaurant Ranking (Quick Sort)");
            System.out.println("14. Popular Food Items (Heap Sort)");
            System.out.println("15. Order ID Sorting (Radix Sort)");
            System.out.println("16. Delivery Scheduling (Activity Selection)");
            System.out.println("17. Delivery Capacity (Fractional Knapsack)");
            System.out.println("18. High Profit Orders (0/1 Knapsack DP)");
            System.out.println("19. Order Growth (LIS)");
            System.out.println("20. Food Preparation (Topological Sort)");
            System.out.println("0. Exit Application");
            System.out.println("====================================================");
            System.out.print("Select a module: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number corresponding to the modules.");
                continue;
            }

            switch (choice) {
                case 1:
                    RestaurantSearch_using_BST.run(scanner);
                    break;
                case 2:
                    OrderDatabase_using_AVLTree.run(scanner);
                    break;
                case 3:
                    MenuIndex_using_BTree.run(scanner);
                    break;
                case 4:
                    MenuPriceRange_using_BPlusTree.run(scanner);
                    break;
                case 5:
                    OrderAnalytics_using_SegmentTree.run(scanner);
                    break;
                case 6:
                    OrderStatistics_using_FenwickTree.run(scanner);
                    break;
                case 7:
                    DeliveryNetwork_using_BFS_DFS.run(scanner);
                    break;
                case 8:
                    DeliveryHub_using_MST.run(scanner);
                    break;
                case 9:
                    ShortestRoute_using_Dijkstra.run(scanner);
                    break;
                case 10:
                    TrafficAnalysis_using_BellmanFord.run(scanner);
                    break;
                case 11:
                    RouteOptimization_using_FloydWarshall.run(scanner);
                    break;
                case 12:
                    OrderSorting_using_MergeSort.run(scanner);
                    break;
                case 13:
                    RestaurantRanking_using_QuickSort.run(scanner);
                    break;
                case 14:
                    PopularFood_using_HeapSort.run(scanner);
                    break;
                case 15:
                    OrderIDSorting_using_RadixSort.run(scanner);
                    break;
                case 16:
                    DeliveryScheduling_using_ActivitySelection.run(scanner);
                    break;
                case 17:
                    DeliveryCapacity_using_FractionalKnapsack.run(scanner);
                    break;
                case 18:
                    ProfitOptimization_using_KnapsackDP.run(scanner);
                    break;
                case 19:
                    OrderGrowth_using_LIS.run(scanner);
                    break;
                case 20:
                    FoodPreparation_using_TopologicalSort.run(scanner);
                    break;
                case 0:
                    System.out.println("\nThank you for using FoodChain Logistics Optimization System. Goodbye!");
                    scanner.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid module choice. Please choose a number from 0 to 20.");
            }
        }
    }
}
