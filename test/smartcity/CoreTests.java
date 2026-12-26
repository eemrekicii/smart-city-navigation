package smartcity;

import edu.princeton.cs.algs4.DijkstraSP;
import edu.princeton.cs.algs4.DirectedEdge;
import edu.princeton.cs.algs4.EdgeWeightedDigraph;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Random;
import smartcity.core.DijkstraShortestPaths;
import smartcity.core.IndexMinHeap;

final class CoreTests {
    private CoreTests() { }

    static void run() {
        Check.test("heap returns keys in sorted order, also after decreaseKey", () -> {
            Random random = new Random(1);
            for (int round = 0; round < 200; round++) {
                int n = random.nextInt(60);
                double[] keys = new double[n];
                IndexMinHeap heap = new IndexMinHeap(n);
                for (int i = 0; i < n; i++) {
                    keys[i] = random.nextInt(50);           // small range: many equal keys
                    heap.insert(i, keys[i]);
                }
                for (int i = 0; i < n; i += 3) {
                    keys[i] -= random.nextInt(20);
                    heap.decreaseKey(i, keys[i]);
                }
                double[] sorted = keys.clone();
                Arrays.sort(sorted);
                for (double expected : sorted) Check.close(expected, keys[heap.removeMin()]);
                Check.equal(true, heap.isEmpty());
            }
        });
        Check.test("heap rejects invalid operations", () -> {
            IndexMinHeap heap = new IndexMinHeap(2);
            Check.fails(NoSuchElementException.class, heap::removeMin);
            Check.fails(NoSuchElementException.class, () -> heap.decreaseKey(0, 1));
            heap.insert(0, 5);
            Check.fails(IllegalArgumentException.class, () -> heap.insert(0, 3));
            Check.fails(IllegalArgumentException.class, () -> heap.decreaseKey(0, 9));
        });
        Check.test("own Dijkstra equals algs4 DijkstraSP on 300 random graphs", () -> {
            Random random = new Random(2);
            for (int round = 0; round < 300; round++) {
                int v = 1 + random.nextInt(40);
                EdgeWeightedDigraph graph = new EdgeWeightedDigraph(v);
                for (int e = random.nextInt(4 * v); e > 0; e--) {   // may be disconnected
                    graph.addEdge(new DirectedEdge(random.nextInt(v), random.nextInt(v), random.nextInt(100) / 10.0));
                }
                int source = random.nextInt(v);
                DijkstraShortestPaths own = new DijkstraShortestPaths(graph, source);
                DijkstraSP library = new DijkstraSP(graph, source);
                for (int target = 0; target < v; target++) {
                    Check.close(library.distTo(target), own.distTo(target));
                    Check.equal(library.hasPathTo(target), own.hasPathTo(target));
                    if (!own.hasPathTo(target)) {
                        Check.equal(null, own.pathTo(target));
                        continue;
                    }
                    int at = source;
                    double sum = 0;
                    for (DirectedEdge edge : own.pathTo(target)) {
                        Check.equal(at, edge.from());
                        at = edge.to();
                        sum += edge.weight();
                    }
                    Check.equal(target, at);
                    Check.close(own.distTo(target), sum);
                }
            }
        });
        Check.test("Dijkstra rejects negative weights and unknown vertices", () -> {
            EdgeWeightedDigraph graph = new EdgeWeightedDigraph(2);
            Check.fails(IllegalArgumentException.class, () -> new DijkstraShortestPaths(graph, 2));
            graph.addEdge(new DirectedEdge(0, 1, -1));
            Check.fails(IllegalArgumentException.class, () -> new DijkstraShortestPaths(graph, 0));
        });
    }
}
