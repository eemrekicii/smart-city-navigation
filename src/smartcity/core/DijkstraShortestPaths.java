package smartcity.core;

import edu.princeton.cs.algs4.DirectedEdge;
import edu.princeton.cs.algs4.EdgeWeightedDigraph;
import edu.princeton.cs.algs4.Stack;

/**
 * OWN IMPLEMENTATION (not algs4): Dijkstra's algorithm from one start vertex.
 *
 * <p>Repeatedly takes the closest unfinished vertex and checks whether going through it
 * shortens the way to its neighbours. Time O(E log V), extra space O(V).
 */
public class DijkstraShortestPaths {
    private final double[] distTo;          // best distance found so far
    private final DirectedEdge[] edgeTo;    // last road on that best route
    private final IndexMinHeap frontier;    // vertices reached but not finished

    public DijkstraShortestPaths(EdgeWeightedDigraph graph, int source) {
        if (source < 0 || source >= graph.V()) {
            throw new IllegalArgumentException("No such vertex: " + source);
        }
        for (int v = 0; v < graph.V(); v++) {       // graph.edges() would copy all edges first
            for (DirectedEdge edge : graph.adj(v)) {
                if (edge.weight() < 0) {
                    throw new IllegalArgumentException("Dijkstra needs non-negative weights: " + edge);
                }
            }
        }

        distTo = new double[graph.V()];
        edgeTo = new DirectedEdge[graph.V()];
        frontier = new IndexMinHeap(graph.V());
        java.util.Arrays.fill(distTo, Double.POSITIVE_INFINITY);

        distTo[source] = 0.0;
        frontier.insert(source, 0.0);
        while (!frontier.isEmpty()) {
            int closest = frontier.removeMin();     // its distance is now final
            for (DirectedEdge edge : graph.adj(closest)) {
                relax(edge);
            }
        }
    }

    /** Is the route to edge.to() shorter if we arrive over this edge? */
    private void relax(DirectedEdge edge) {
        int to = edge.to();
        double candidate = distTo[edge.from()] + edge.weight();
        if (candidate >= distTo[to]) return;

        distTo[to] = candidate;
        edgeTo[to] = edge;
        if (frontier.contains(to)) frontier.decreaseKey(to, candidate);
        else frontier.insert(to, candidate);
    }

    /** Distance to the vertex, or infinity when it cannot be reached. */
    public double distTo(int vertex) {
        return distTo[vertex];
    }

    public boolean hasPathTo(int vertex) {
        return distTo[vertex] < Double.POSITIVE_INFINITY;
    }

    /** Roads from the source to the vertex in travel order, or null when unreachable. */
    public Iterable<DirectedEdge> pathTo(int vertex) {
        if (!hasPathTo(vertex)) return null;
        Stack<DirectedEdge> path = new Stack<>();   // we walk backwards, the stack reverses it
        for (DirectedEdge edge = edgeTo[vertex]; edge != null; edge = edgeTo[edge.from()]) {
            path.push(edge);
        }
        return path;
    }
}
