import java.io.*;
import java.util.*;

/** Reads city.txt. Roads are written with names; the hash table converts name -> graph index. */
public class CityLoader {
    private static String nextLine(BufferedReader br) throws IOException {
        String s;
        while ((s = br.readLine()) != null) {
            s = s.trim();
            if (!s.isEmpty()) return s;
        }
        throw new IOException("File ended earlier than expected");
    }

    public static Graph load(String path) throws IOException {
        Graph g = new Graph();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            StringTokenizer st = new StringTokenizer(nextLine(br));
            int n = Integer.parseInt(st.nextToken());
            int m = Integer.parseInt(st.nextToken());
            for (int i = 0; i < n; i++) {
                st = new StringTokenizer(nextLine(br));
                String name = st.nextToken();
                char type = Character.toUpperCase(st.nextToken().charAt(0));
                if (g.addLocation(name, type) < 0) System.out.println("Warning: could not add location " + name);
            }
            for (int i = 0; i < m; i++) {
                st = new StringTokenizer(nextLine(br));
                String a = st.nextToken(), b = st.nextToken();
                double w = Double.parseDouble(st.nextToken());
                Location la = g.table.get(a), lb = g.table.get(b);   // hash table lookup
                if (la == null || lb == null) { System.out.println("Warning: unknown location in road " + a + " - " + b); continue; }
                if (!g.addRoad(la.index, lb.index, w)) System.out.println("Warning: skipped road " + a + " - " + b);
            }
        }
        return g;
    }
}
