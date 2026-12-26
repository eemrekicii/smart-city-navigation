package smartcity.model;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.DirectedEdge;
import edu.princeton.cs.algs4.EdgeWeightedDigraph;
import edu.princeton.cs.algs4.SeparateChainingHashST;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.RedBlackBST;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The city: named locations (vertices) and one-way roads (weighted directed edges).
 *
 * <p>algs4 graphs cannot remove an edge. Our own ordered table {@code roads} is therefore the
 * source of truth, and the graphs are rebuilt from it the first time they are needed after a change.
 */
public class CityMap {
    private final List<String> names = new ArrayList<>();                   // vertex -> name
    private final SeparateChainingHashST<String, Integer> vertices = new SeparateChainingHashST<>();        // lower-case name -> vertex
    private final RedBlackBST<Long, DirectedEdge> roads = new RedBlackBST<>();

    private EdgeWeightedDigraph weightedGraph;      // null = must be rebuilt
    private Digraph unweightedGraph;                // same roads without lengths, for BFS

    public void addLocation(String name) {
        String clean = name.trim();
        if (clean.isEmpty()) throw new IllegalArgumentException("Location name is empty");
        if (clean.contains(",")) throw new IllegalArgumentException("Location name contains a comma: " + clean);
        if (hasLocation(clean)) throw new IllegalArgumentException("Location already exists: " + clean);
        vertices.put(key(clean), names.size());
        names.add(clean);
        graphsAreOutdated();
    }

    public boolean hasLocation(String name) {
        return vertices.contains(key(name));
    }

    /** Vertex number of a location. Upper and lower case do not matter. */
    public int vertexOf(String name) {
        Integer vertex = vertices.get(key(name));
        if (vertex == null) throw new IllegalArgumentException("Unknown location: " + name.trim());
        return vertex;
    }

    public String nameOf(int vertex) {
        return names.get(vertex);
    }

    public int locationCount() {
        return names.size();
    }

    /** Number of one-way roads (a two-way street counts twice). */
    public int roadCount() {
        return roads.size();
    }

    public boolean hasRoad(String from, String to) {
        return roads.contains(roadKey(vertexOf(from), vertexOf(to)));
    }

    public void addRoad(String from, String to, double km) {
        checkNewRoad(from, to, km);
        int v = vertexOf(from);
        int w = vertexOf(to);
        roads.put(roadKey(v, w), new DirectedEdge(v, w, km));
        graphsAreOutdated();
    }

    /** Adds both directions, or nothing at all if either direction is invalid. */
    public void addTwoWayRoad(String a, String b, double km) {
        checkNewRoad(a, b, km);
        checkNewRoad(b, a, km);
        addRoad(a, b, km);
        addRoad(b, a, km);
    }

    /** Closes the road in this direction only. Returns false when there was no such road. */
    public boolean removeRoad(String from, String to) {
        long key = roadKey(vertexOf(from), vertexOf(to));
        if (!roads.contains(key)) return false;
        roads.delete(key);
        graphsAreOutdated();
        return true;
    }

    /** Length of the direct road between two vertices. */
    public double roadLength(int from, int to) {
        DirectedEdge edge = roads.get(roadKey(from, to));
        if (edge == null) throw new IllegalArgumentException("No road " + nameOf(from) + " -> " + nameOf(to));
        return edge.weight();
    }

    /** All roads leaving a location. */
    public Iterable<Road> roadsFrom(String name) {
        Queue<Road> result = new Queue<>();
        for (DirectedEdge edge : weightedGraph().adj(vertexOf(name))) result.enqueue(toRoad(edge));
        return result;
    }

    public Iterable<Road> roads() {
        Queue<Road> result = new Queue<>();
        for (long key : keys()) result.enqueue(toRoad(roads.get(key)));
        return result;
    }

    public EdgeWeightedDigraph weightedGraph() {
        if (weightedGraph == null) rebuildGraphs();
        return weightedGraph;
    }

    public Digraph unweightedGraph() {
        if (unweightedGraph == null) rebuildGraphs();
        return unweightedGraph;
    }

    private void rebuildGraphs() {
        weightedGraph = new EdgeWeightedDigraph(names.size());
        unweightedGraph = new Digraph(names.size());
        for (long key : keys()) {
            DirectedEdge edge = roads.get(key);
            weightedGraph.addEdge(edge);
            unweightedGraph.addEdge(edge.from(), edge.to());
        }
    }

    private void graphsAreOutdated() {
        weightedGraph = null;
        unweightedGraph = null;
    }

    private void checkNewRoad(String from, String to, double km) {
        int v = vertexOf(from);
        int w = vertexOf(to);
        if (v == w) throw new IllegalArgumentException("A road must connect two different locations");
        if (!(km > 0) || Double.isInfinite(km)) {       // !(km > 0) also catches NaN
            throw new IllegalArgumentException("Road length must be a positive number");
        }
        if (roads.contains(roadKey(v, w))) {
            throw new IllegalArgumentException("Road already exists: " + nameOf(v) + " -> " + nameOf(w));
        }
    }

    private Iterable<Long> keys() {
        return roads.isEmpty() ? new Queue<>() : roads.keys();
    }

    private Road toRoad(DirectedEdge edge) {
        return new Road(nameOf(edge.from()), nameOf(edge.to()), edge.weight());
    }

    /** Packs both vertex numbers into one long: "from" in the upper half, "to" in the lower half. */
    private static long roadKey(int from, int to) {
        return ((long) from << 32) | to;
    }

    /** Locale.ROOT: on a Turkish computer "I" would otherwise become a dotless i. */
    private static String key(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
