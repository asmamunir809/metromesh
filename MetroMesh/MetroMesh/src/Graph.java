import java.util.*;

/** Module 2: city graph stored as adjacency list AND adjacency matrix. */
public class Graph {
    public static final double INF = Double.POSITIVE_INFINITY;
    public static final int MAX = 100;

    public static class Edge {
        int to; double w;
        Edge(int to, double w) { this.to = to; this.w = w; }
    }

    public ArrayList<ArrayList<Edge>> adj = new ArrayList<>();
    public double[][] mat = new double[MAX][MAX];
    public Location[] locs = new Location[MAX];
    public boolean[] active = new boolean[MAX];
    public LocationHashTable table = new LocationHashTable();
    public int n = 0;        // slots used (deleted locations keep their slot)
    public int roads = 0;

    public Graph() {
        for (double[] row : mat) Arrays.fill(row, INF);
    }

    public int addLocation(String name, char type) {
        if (n >= MAX || table.get(name) != null) return -1;
        int idx = n++;
        locs[idx] = new Location(name, type, idx);
        active[idx] = true;
        adj.add(new ArrayList<>());
        table.put(locs[idx]);
        return idx;
    }

    public boolean removeLocation(String name) {
        Location l = table.get(name);
        if (l == null) return false;
        int i = l.index;
        for (Edge e : new ArrayList<>(adj.get(i))) removeRoad(i, e.to);
        active[i] = false;
        table.remove(name);
        return true;
    }

    private boolean valid(int i) { return i >= 0 && i < n && active[i]; }

    public boolean addRoad(int u, int v, double w) {
        if (!valid(u) || !valid(v) || u == v || w <= 0 || mat[u][v] != INF) return false;
        adj.get(u).add(new Edge(v, w));
        adj.get(v).add(new Edge(u, w));
        mat[u][v] = mat[v][u] = w;
        roads++;
        return true;
    }

    public boolean removeRoad(int u, int v) {
        if (!valid(u) || !valid(v) || mat[u][v] == INF) return false;
        adj.get(u).removeIf(e -> e.to == v);
        adj.get(v).removeIf(e -> e.to == u);
        mat[u][v] = mat[v][u] = INF;
        roads--;
        return true;
    }

    public int activeCount() {
        int c = 0;
        for (int i = 0; i < n; i++) if (active[i]) c++;
        return c;
    }

    public void displayList() {
        System.out.println("Adjacency List:");
        for (int i = 0; i < n; i++) {
            if (!active[i]) continue;
            StringBuilder sb = new StringBuilder();
            for (Edge e : adj.get(i))
                sb.append(" (").append(locs[e.to].name).append(", ").append(e.w).append(")");
            System.out.println(locs[i].name + " ->" + (sb.length() == 0 ? " (no roads)" : sb));
        }
    }

    public void displayMatrix() {
        System.out.println("Adjacency Matrix (INF = no direct road):");
        for (int i = 0; i < n; i++) if (active[i]) System.out.printf("  %2d = %s%n", i, locs[i].name);
        System.out.print("\n     ");
        for (int j = 0; j < n; j++) if (active[j]) System.out.printf("%6d", j);
        System.out.println();
        for (int i = 0; i < n; i++) {
            if (!active[i]) continue;
            System.out.printf("%4d ", i);
            for (int j = 0; j < n; j++) {
                if (!active[j]) continue;
                if (i == j) System.out.printf("%6s", "0");
                else if (mat[i][j] == INF) System.out.printf("%6s", "INF");
                else System.out.printf("%6.1f", mat[i][j]);
            }
            System.out.println();
        }
    }

    public void stats() {
        System.out.println("Number of locations: " + activeCount());
        System.out.println("Number of roads    : " + roads);
        int max = -1;
        for (int i = 0; i < n; i++) if (active[i]) max = Math.max(max, adj.get(i).size());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++)
            if (active[i] && adj.get(i).size() == max) sb.append(sb.length() > 0 ? ", " : "").append(locs[i].name);
        System.out.println("Busiest junction   : " + sb + " (" + max + " roads)");
    }
}
