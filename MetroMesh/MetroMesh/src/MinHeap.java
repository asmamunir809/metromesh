import java.util.Arrays;

/** Own binary Min-Heap, used by Prim and Dijkstra. */
public class MinHeap {
    public static class Entry {
        double key; int v; int from;
        Entry(double key, int v, int from) { this.key = key; this.v = v; this.from = from; }
    }

    private Entry[] a = new Entry[16];
    private int size = 0;

    public boolean isEmpty() { return size == 0; }

    public void insert(double key, int v, int from) {
        if (size == a.length) a = Arrays.copyOf(a, size * 2);
        a[size] = new Entry(key, v, from);
        up(size++);
    }

    public Entry extractMin() {
        Entry top = a[0];
        a[0] = a[--size];
        a[size] = null;
        if (size > 0) down(0);
        return top;
    }

    private void up(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (a[p].key <= a[i].key) break;
            swap(i, p); i = p;
        }
    }

    private void down(int i) {
        while (true) {
            int l = 2 * i + 1, r = l + 1, s = i;
            if (l < size && a[l].key < a[s].key) s = l;
            if (r < size && a[r].key < a[s].key) s = r;
            if (s == i) break;
            swap(i, s); i = s;
        }
    }

    private void swap(int i, int j) { Entry t = a[i]; a[i] = a[j]; a[j] = t; }
}
