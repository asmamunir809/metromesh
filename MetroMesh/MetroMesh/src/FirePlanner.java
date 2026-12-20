/** Module 6: Floyd-Warshall, all-pairs paths, best fire-station location (graph centre). */
public class FirePlanner {
    private final Graph g;
    private final double[][] d;
    private final int[][] next;

    public FirePlanner(Graph g) {
        this.g = g;
        int n = g.n;
        d = new double[n][n];
        next = new int[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                d[i][j] = (i == j) ? 0 : g.mat[i][j];
                next[i][j] = (i != j && g.mat[i][j] < Graph.INF) ? j : -1;
            }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++) {
                if (d[i][k] == Graph.INF) continue;
                for (int j = 0; j < n; j++)
                    if (d[k][j] != Graph.INF && d[i][k] + d[k][j] < d[i][j]) {
                        d[i][j] = d[i][k] + d[k][j];
                        next[i][j] = next[i][k];
                    }
            }
    }

    public void printTable() {
        for (int i = 0; i < g.n; i++) if (g.active[i]) System.out.printf("  %2d = %s%n", i, g.locs[i].name);
        System.out.print("\n     ");
        for (int j = 0; j < g.n; j++) if (g.active[j]) System.out.printf("%6d", j);
        System.out.println();
        for (int i = 0; i < g.n; i++) {
            if (!g.active[i]) continue;
            System.out.printf("%4d ", i);
            for (int j = 0; j < g.n; j++) {
                if (!g.active[j]) continue;
                if (d[i][j] == Graph.INF) System.out.printf("%6s", "INF");
                else System.out.printf("%6.1f", d[i][j]);
            }
            System.out.println();
        }
    }

    public void printPath(int a, int b) {
        if (d[a][b] == Graph.INF) { System.out.println("No route between " + g.locs[a].name + " and " + g.locs[b].name + "."); return; }
        StringBuilder sb = new StringBuilder(g.locs[a].name);
        for (int x = a; x != b; ) {
            x = next[x][b];
            sb.append(" -> ").append(g.locs[x].name);
        }
        System.out.println(sb + " : " + String.format("%.1f", d[a][b]) + " km");
    }

    public void recommend() {
        int best = -1; double bestEcc = Graph.INF; boolean disconnected = false;
        for (int i = 0; i < g.n; i++) {
            if (!g.active[i]) continue;
            double ecc = 0;
            for (int j = 0; j < g.n; j++) {
                if (!g.active[j] || i == j) continue;
                if (d[i][j] == Graph.INF) disconnected = true;
                else ecc = Math.max(ecc, d[i][j]);
            }
            System.out.printf("%-18s farthest location: %.1f km%n", g.locs[i].name, ecc);
            if (best == -1 || ecc < bestEcc) { best = i; bestEcc = ecc; }
        }
        if (best == -1) { System.out.println("No locations."); return; }
        if (disconnected) System.out.println("Warning: city is not connected; unreachable locations were ignored.");
        System.out.println("\nRecommended fire station: " + g.locs[best].name
                + " (farthest location is only " + String.format("%.1f", bestEcc) + " km away)");
    }
}
