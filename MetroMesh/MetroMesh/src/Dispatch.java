import java.util.*;

/** Module 5: Dijkstra for emergency dispatch. */
public class Dispatch {
    static class Route {
        int hospital; double dist; ArrayList<Integer> path = new ArrayList<>();
    }

    static void dijkstra(Graph g, int src, double[] dist, int[] prev) {
        Arrays.fill(dist, Graph.INF); Arrays.fill(prev, -1);
        dist[src] = 0;
        MinHeap h = new MinHeap();
        h.insert(0, src, -1);
        while (!h.isEmpty()) {
            MinHeap.Entry e = h.extractMin();
            if (e.key > dist[e.v]) continue;
            for (Graph.Edge ed : g.adj.get(e.v)) {
                double nd = e.key + ed.w;
                if (nd < dist[ed.to]) { dist[ed.to] = nd; prev[ed.to] = e.v; h.insert(nd, ed.to, e.v); }
            }
        }
    }

    /** roads are two-way, so run Dijkstra from the emergency and pick the closest reachable hospital */
    static Route nearestHospital(Graph g, int emergency) {
        double[] dist = new double[Graph.MAX];
        int[] prev = new int[Graph.MAX];
        dijkstra(g, emergency, dist, prev);
        int best = -1;
        for (int i = 0; i < g.n; i++)
            if (g.active[i] && g.locs[i].isHospital() && dist[i] < Graph.INF && (best == -1 || dist[i] < dist[best])) best = i;
        if (best == -1) return null;
        Route r = new Route();
        r.hospital = best; r.dist = dist[best];
        for (int x = best; x != -1; x = prev[x]) r.path.add(x);   // hospital -> ... -> emergency
        return r;
    }

    static void print(Graph g, Route r) {
        ArrayList<String> names = new ArrayList<>();
        for (int x : r.path) names.add(g.locs[x].name);
        System.out.println(String.join(" -> ", names) + " : " + String.format("%.1f", r.dist) + " km");
    }

    public static void run(Graph g) {
        int e = Main.askLocation(g, "Emergency location: ");
        if (e < 0) return;
        Route r = nearestHospital(g, e);
        if (r == null) { System.out.println("No hospital can reach " + g.locs[e].name + " (location is cut off)."); return; }
        System.out.println("Nearest hospital: " + g.locs[r.hospital].name);
        print(g, r);

        if (!Main.read("Close a road and re-route? (y/n): ").equalsIgnoreCase("y")) return;
        int a = Main.askLocation(g, "Road start: ");
        int b = Main.askLocation(g, "Road end  : ");
        if (a < 0 || b < 0) return;
        double w = g.mat[a][b];
        if (!g.removeRoad(a, b)) { System.out.println("There is no road between these locations."); return; }
        System.out.println("Road closed: " + g.locs[a].name + " - " + g.locs[b].name);
        Route r2 = nearestHospital(g, e);
        if (r2 == null) {
            System.out.println("After closing this road NO hospital can reach " + g.locs[e].name + ".");
        } else {
            System.out.println("New nearest hospital: " + g.locs[r2.hospital].name);
            print(g, r2);
            double diff = r2.dist - r.dist;
            if (diff < 1e-9) System.out.println("Route length is unchanged.");
            else System.out.println("New route is " + String.format("%.1f", diff) + " km longer.");
        }
        if (Main.read("Reopen the road? (y/n): ").equalsIgnoreCase("y")) {
            g.addRoad(a, b, w);
            System.out.println("Road reopened.");
        }
    }
}
