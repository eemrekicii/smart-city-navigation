package smartcity.core;

import java.util.NoSuchElementException;

/**
 * OWN IMPLEMENTATION (not algs4): a binary min-heap of vertices ordered by distance.
 *
 * <p>Besides the heap itself we remember where every vertex sits in it. That lets
 * {@link #decreaseKey} find a vertex in O(1) and repair the heap in O(log n).
 */
public class IndexMinHeap {
    private static final int ABSENT = -1;

    private final int[] heap;       // heap[slot] = vertex; children of slot k are 2k+1 and 2k+2
    private final int[] slotOf;     // slotOf[vertex] = its slot in heap, or ABSENT
    private final double[] keys;    // keys[vertex] = its distance
    private int size;

    public IndexMinHeap(int capacity) {
        if (capacity < 0) throw new IllegalArgumentException("Capacity must not be negative");
        heap = new int[capacity];
        slotOf = new int[capacity];
        keys = new double[capacity];
        java.util.Arrays.fill(slotOf, ABSENT);
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public boolean contains(int vertex) {
        return slotOf[vertex] != ABSENT;
    }

    /** Adds a vertex at the bottom of the heap and lets it rise. O(log n). */
    public void insert(int vertex, double key) {
        if (contains(vertex)) throw new IllegalArgumentException("Vertex already in heap: " + vertex);
        keys[vertex] = key;
        heap[size] = vertex;
        slotOf[vertex] = size;
        swim(size);
        size++;
    }

    /** Lowers the key of a vertex already in the heap. O(log n). */
    public void decreaseKey(int vertex, double key) {
        if (!contains(vertex)) throw new NoSuchElementException("Vertex not in heap: " + vertex);
        if (key > keys[vertex]) throw new IllegalArgumentException("New key is larger than the old key");
        keys[vertex] = key;
        swim(slotOf[vertex]);
    }

    /** Removes and returns the vertex with the smallest key. O(log n). */
    public int removeMin() {
        if (isEmpty()) throw new NoSuchElementException("Heap is empty");
        int min = heap[0];
        size--;
        swap(0, size);          // move the last vertex to the root...
        slotOf[min] = ABSENT;
        sink(0);                // ...and let it sink to its place
        return min;
    }

    private void swim(int slot) {
        while (slot > 0) {
            int parent = (slot - 1) / 2;
            if (!less(slot, parent)) return;
            swap(slot, parent);
            slot = parent;
        }
    }

    private void sink(int slot) {
        while (2 * slot + 1 < size) {
            int child = 2 * slot + 1;
            if (child + 1 < size && less(child + 1, child)) child++;   // pick the smaller child
            if (!less(child, slot)) return;
            swap(slot, child);
            slot = child;
        }
    }

    private boolean less(int slotA, int slotB) {
        return keys[heap[slotA]] < keys[heap[slotB]];
    }

    private void swap(int slotA, int slotB) {
        int a = heap[slotA];
        int b = heap[slotB];
        heap[slotA] = b;
        heap[slotB] = a;
        slotOf[b] = slotA;
        slotOf[a] = slotB;
    }
}
