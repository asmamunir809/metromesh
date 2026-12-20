import java.util.*;

/** Module 4: Kruskal (with DisjointSet) and Prim (with MinHeap). */
public class FibrePlanner {
    private static class Road {
        int u, v; double w;
        Road(int u, int v, double w) { this.u = u; this.v = v; this.w = w; }
    }

    public static double kruskal(Graph g) {
        ArrayList<Road> roads = new ArrayList<>();
        for (int u = 0; u < g.n; u++) {
            if (!g.active[u]) continue;
            for (Graph.Edge e : g.adj.get(u)) if (u < e.to) roads.add(new Road(u, e.to, e.w));
        }
        roads.sort((a, b) -> Double.compare(a.w, b.w));
        DisjointSet ds = new DisjointSet(Graph.MAX);
        double total = 0; int used = 0;
        System.out.println("--- Kruskal (roads sorted by length) ---");
        for (Road r : roads) {
            String name = g.locs[r.u].name + " - " + g.locs[r.v].name + " (" + r.w + " km)";
            if (ds.union(r.u, r.v)) {
                System.out.println("ACCEPTED: " + name + "  -> connects two separate groups");
                total += r.w; used++;
            } else {
                System.out.println("REJECTED: " + name + "  -> would form a cycle (already connected)");
            }
        }
        System.out.println("Kruskal: " + used + " roads selected, total cable = " + String.format("%.1f", total) + " km");
        return total;
    }

    public static double prim(Graph g, int start) {
        boolean[] vis = new boolean[Graph.MAX];
        MinHeap h = new MinHeap();
        h.insert(0, start, -1);
        double total = 0; int used = 0, reached = 0;
        System.out.println("--- Prim (central office: " + g.locs[start].name + ") ---");
        while (!h.isEmpty()) {
            MinHeap.Entry e = h.extractMin();
            if (vis[e.v]) continue;
            vis[e.v] = true; reached++;
            if (e.from >= 0) {
                System.out.println("SELECTED: " + g.locs[e.from].name + " - " + g.locs[e.v].name + " (" + e.key + " km)");
                total += e.key; used++;
            }
            for (Graph.Edge ed : g.adj.get(e.v)) if (!vis[ed.to]) h.insert(ed.w, ed.to, e.v);
        }
        System.out.println("Prim: " + used + " roads selected, total cable = " + String.format("%.1f", total) + " km");
        if (reached < g.activeCount())
            System.out.println("Note: city is not connected; Prim only reached " + reached + " of " + g.activeCount() + " locations.");
        return total;
    }

    public static void run(Graph g, int start) {
        double k = kruskal(g);
        System.out.println();
        double p = prim(g, start);
        System.out.println();
        if (Math.abs(k - p) < 1e-9) System.out.println("Both totals match: " + String.format("%.1f", k) + " km");
        else System.out.println("Totals differ (Kruskal " + k + " vs Prim " + p + ") - the city is probably disconnected.");
    }
}
