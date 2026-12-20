/** Module 1: own hash table (separate chaining), key = location name (case-insensitive). */
public class LocationHashTable {
    private static class Node {
        String key; Location value; Node next;
        Node(String k, Location v) { key = k; value = v; }
    }

    private final int capacity = 17;           // small prime so collisions are visible
    private Node[] buckets = new Node[capacity];
    private int size = 0;

    // own string hash: polynomial rolling hash (base 31), reduced mod capacity
    private int hash(String key) {
        int h = 7;
        for (int i = 0; i < key.length(); i++) {
            h = (h * 31 + key.charAt(i)) % capacity;
        }
        return h;
    }

    public boolean put(Location loc) {
        String key = loc.name.toLowerCase();
        int idx = hash(key);
        Node cur = buckets[idx], last = null;
        while (cur != null) {
            if (cur.key.equals(key)) return false;   // duplicate
            last = cur; cur = cur.next;
        }
        Node n = new Node(key, loc);
        if (last == null) buckets[idx] = n; else last.next = n;
        size++;
        return true;
    }

    public Location get(String name) {
        String key = name.toLowerCase();
        for (Node cur = buckets[hash(key)]; cur != null; cur = cur.next)
            if (cur.key.equals(key)) return cur.value;
        return null;
    }

    public boolean remove(String name) {
        String key = name.toLowerCase();
        int idx = hash(key);
        Node cur = buckets[idx], prev = null;
        while (cur != null) {
            if (cur.key.equals(key)) {
                if (prev == null) buckets[idx] = cur.next; else prev.next = cur.next;
                size--;
                return true;
            }
            prev = cur; cur = cur.next;
        }
        return false;
    }

    public void display() {
        int collisions = 0;
        System.out.println("Bucket : entries");
        for (int i = 0; i < capacity; i++) {
            System.out.printf("[%2d]   : ", i);
            if (buckets[i] == null) { System.out.println("(empty)"); continue; }
            int len = 0;
            StringBuilder sb = new StringBuilder();
            for (Node c = buckets[i]; c != null; c = c.next) {
                if (len > 0) sb.append(" -> ");
                sb.append(c.value.name);
                len++;
            }
            collisions += len - 1;
            System.out.println(sb);
        }
        System.out.println("Entries: " + size + " | Buckets: " + capacity);
        System.out.println("Collisions: " + collisions);
        System.out.printf("Load factor: %.2f%n", (double) size / capacity);
    }
}
