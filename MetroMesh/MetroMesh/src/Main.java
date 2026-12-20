import java.util.*;

public class Main {
    static final String PROJECT_NAME = "MetroMesh City Planner";
    static final Scanner sc = new Scanner(System.in);

    static String read(String prompt) {
        System.out.print(prompt);
        return sc.hasNextLine() ? sc.nextLine().trim() : "0";   // "0" at end of input = go back / exit
    }

    static int readInt(String prompt) {
        try { return Integer.parseInt(read(prompt)); } catch (NumberFormatException e) { return -1; }
    }

    static double readDouble(String prompt) {
        try { return Double.parseDouble(read(prompt)); } catch (NumberFormatException e) { return -1; }
    }

    static int askLocation(Graph g, String prompt) {
        String name = read(prompt);
        Location l = g.table.get(name);
        if (l == null) { System.out.println("Location '" + name + "' not found."); return -1; }
        return l.index;
    }

    public static void main(String[] args) {
        Graph g;
        try {
            g = CityLoader.load("data/city.txt");
        } catch (Exception e) {
            System.out.println("Could not load data/city.txt: " + e.getMessage());
            return;
        }
        System.out.println("Loaded " + g.activeCount() + " locations and " + g.roads + " roads.");
        while (true) {
            System.out.println("\n===== " + PROJECT_NAME + " =====");
            System.out.println("1. Location Directory (Hashing)");
            System.out.println("2. City Map (Graph)");
            System.out.println("3. Network Check (BFS / DFS)");
            System.out.println("4. Fibre Network Planner (Kruskal / Prim)");
            System.out.println("5. Emergency Dispatch (Dijkstra)");
            System.out.println("6. Fire Station Planner (Floyd-Warshall)");
            System.out.println("0. Exit");
            int c = readInt("Choice: ");
            switch (c) {
                case 1: module1(g); break;
                case 2: module2(g); break;
                case 3: module3(g); break;
                case 4: module4(g); break;
                case 5: Dispatch.run(g); break;
                case 6: module6(g); break;
                case 0: System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    static void module1(Graph g) {
        while (true) {
            System.out.println("\n--- Module 1: Location Directory ---");
            System.out.println("1. Search location  2. Add location  3. Delete location  4. Display hash table  0. Back");
            int c = readInt("Choice: ");
            if (c == 0) return;
            if (c == 1) {
                Location l = g.table.get(read("Location name: "));
                if (l == null) { System.out.println("Not found."); continue; }
                System.out.println("Name: " + l.name + " | Type: " + l.typeName() + " | Graph index: " + l.index);
                if (g.adj.get(l.index).isEmpty()) System.out.println("No roads connected.");
                for (Graph.Edge e : g.adj.get(l.index))
                    System.out.println("  road to " + g.locs[e.to].name + " : " + e.w + " km");
            } else if (c == 2) {
                String name = read("New location name (use _ instead of spaces): ");
                String t = read("Type (H = hospital, N = normal): ").toUpperCase();
                if (name.isEmpty() || name.contains(" ") || !(t.equals("H") || t.equals("N"))) { System.out.println("Invalid input."); continue; }
                if (g.addLocation(name, t.charAt(0)) < 0) System.out.println("Could not add (duplicate name or city full).");
                else System.out.println("Added. Use Module 2 to add roads to it.");
            } else if (c == 3) {
                if (g.removeLocation(read("Location to delete: "))) System.out.println("Deleted (and all its roads).");
                else System.out.println("Not found.");
            } else if (c == 4) {
                g.table.display();
            } else System.out.println("Invalid choice.");
        }
    }

    static void module2(Graph g) {
        while (true) {
            System.out.println("\n--- Module 2: City Map ---");
            System.out.println("1. Show adjacency list  2. Show adjacency matrix  3. Add road  4. Remove road  5. Statistics  0. Back");
            int c = readInt("Choice: ");
            if (c == 0) return;
            if (c == 1) g.displayList();
            else if (c == 2) g.displayMatrix();
            else if (c == 3) {
                int a = askLocation(g, "From: "); if (a < 0) continue;
                int b = askLocation(g, "To: ");   if (b < 0) continue;
                double w = readDouble("Distance (km): ");
                if (g.addRoad(a, b, w)) System.out.println("Road added.");
                else System.out.println("Could not add (road exists, same location, or bad distance).");
            } else if (c == 4) {
                int a = askLocation(g, "From: "); if (a < 0) continue;
                int b = askLocation(g, "To: ");   if (b < 0) continue;
                System.out.println(g.removeRoad(a, b) ? "Road removed." : "No such road.");
            } else if (c == 5) g.stats();
            else System.out.println("Invalid choice.");
        }
    }

    static void module3(Graph g) {
        while (true) {
            System.out.println("\n--- Module 3: Network Check ---");
            System.out.println("1. BFS  2. DFS  3. Is the city connected?  4. Fewest roads between two locations  0. Back");
            int c = readInt("Choice: ");
            if (c == 0) return;
            if (c == 1 || c == 2) {
                int s = askLocation(g, "Start location: "); if (s < 0) continue;
                if (c == 1) Traversal.bfs(g, s); else Traversal.dfs(g, s);
            } else if (c == 3) Traversal.connectivity(g);
            else if (c == 4) {
                int a = askLocation(g, "From: "); if (a < 0) continue;
                int b = askLocation(g, "To: ");   if (b < 0) continue;
                Traversal.fewestRoads(g, a, b);
            } else System.out.println("Invalid choice.");
        }
    }

    static void module4(Graph g) {
        int s = askLocation(g, "Central office location: ");
        if (s < 0) return;
        System.out.println();
        FibrePlanner.run(g, s);
    }

    static void module6(Graph g) {
        while (true) {
            System.out.println("\n--- Module 6: Fire Station Planner ---");
            System.out.println("1. All-pairs distance table  2. Shortest path between two locations  3. Recommend fire station  0. Back");
            int c = readInt("Choice: ");
            if (c == 0) return;
            FirePlanner fp = new FirePlanner(g);     // recomputed so it always matches the current map
            if (c == 1) fp.printTable();
            else if (c == 2) {
                int a = askLocation(g, "From: "); if (a < 0) continue;
                int b = askLocation(g, "To: ");   if (b < 0) continue;
                fp.printPath(a, b);
            } else if (c == 3) fp.recommend();
            else System.out.println("Invalid choice.");
        }
    }
}
