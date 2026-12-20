import java.util.*;

/** Module 3: BFS, DFS, connectivity, fewest roads. */
public class Traversal {
    public static void bfs(Graph g, int s) {
        boolean[] vis = new boolean[Graph.MAX];
        ArrayDeque<Integer> q = new ArrayDeque<>();
        ArrayList<String> order = new ArrayList<>();
        vis[s] = true; q.add(s);
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(g.locs[u].name);
            for (Graph.Edge e : g.adj.get(u))
                if (!vis[e.to]) { vis[e.to] = true; q.add(e.to); }
        }
        System.out.println("BFS: " + String.join(" -> ", order));
    }

    public static void dfs(Graph g, int s) {
        ArrayList<String> order = new ArrayList<>();
        dfsVisit(g, s, new boolean[Graph.MAX], order);
        System.out.println("DFS: " + String.join(" -> ", order));
    }

    private static void dfsVisit(Graph g, int u, boolean[] vis, ArrayList<String> order) {
        vis[u] = true;
        order.add(g.locs[u].name);
        for (Graph.Edge e : g.adj.get(u))
            if (!vis[e.to]) dfsVisit(g, e.to, vis, order);
    }

    public static void connectivity(Graph g) {
        boolean[] vis = new boolean[Graph.MAX];
        int areas = 0;
        for (int s = 0; s < g.n; s++) {
            if (!g.active[s] || vis[s]) continue;
            areas++;
            ArrayList<String> members = new ArrayList<>();
            ArrayDeque<Integer> q = new ArrayDeque<>();
            vis[s] = true; q.add(s);
            while (!q.isEmpty()) {
                int u = q.poll();
                members.add(g.locs[u].name);
                for (Graph.Edge e : g.adj.get(u))
                    if (!vis[e.to]) { vis[e.to] = true; q.add(e.to); }
            }
            System.out.println("Area " + areas + " (" + members.size() + " locations): " + String.join(", ", members));
        }
        if (areas <= 1) System.out.println("The whole city is CONNECTED.");
        else System.out.println("The city is NOT connected: " + areas + " separate areas.");
    }

    public static void fewestRoads(Graph g, int s, int t) {
        int[] dist = new int[Graph.MAX], prev = new int[Graph.MAX];
        Arrays.fill(dist, -1); Arrays.fill(prev, -1);
        ArrayDeque<Integer> q = new ArrayDeque<>();
        dist[s] = 0; q.add(s);
        while (!q.isEmpty()) {
            int u = q.poll();
            for (Graph.Edge e : g.adj.get(u))
                if (dist[e.to] == -1) { dist[e.to] = dist[u] + 1; prev[e.to] = u; q.add(e.to); }
        }
        if (dist[t] == -1) { System.out.println("No route between these two locations."); return; }
        ArrayList<String> path = new ArrayList<>();
        for (int x = t; x != -1; x = prev[x]) path.add(0, g.locs[x].name);
        System.out.println("Fewest roads: " + dist[t]);
        System.out.println("Path: " + String.join(" -> ", path));
    }
}
