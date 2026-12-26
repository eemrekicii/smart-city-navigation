package smartcity.route;

import edu.princeton.cs.algs4.BreadthFirstDirectedPaths;
import edu.princeton.cs.algs4.DirectedEdge;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import smartcity.core.DijkstraShortestPaths;
import smartcity.model.CityMap;

/** Answers route questions on a city map. An empty result means "not reachable". */
public class RoutePlanner {
    private final CityMap map;

    public RoutePlanner(CityMap map) {
        this.map = map;
    }

    /** The route with the smallest total distance (own Dijkstra). */
    public Optional<Route> shortestRoute(String from, String to) {
        int source = map.vertexOf(from);
        int target = map.vertexOf(to);
        DijkstraShortestPaths dijkstra = new DijkstraShortestPaths(map.weightedGraph(), source);
        if (!dijkstra.hasPathTo(target)) return Optional.empty();

        List<String> stops = new ArrayList<>();
        stops.add(map.nameOf(source));
        for (DirectedEdge edge : dijkstra.pathTo(target)) stops.add(map.nameOf(edge.to()));
        return Optional.of(new Route(stops, dijkstra.distTo(target)));
    }

    /** The route with the fewest road segments (algs4 BFS). It ignores road lengths. */
    public Optional<Route> fewestRoadsRoute(String from, String to) {
        int source = map.vertexOf(from);
        int target = map.vertexOf(to);
        BreadthFirstDirectedPaths bfs = new BreadthFirstDirectedPaths(map.unweightedGraph(), source);
        if (!bfs.hasPathTo(target)) return Optional.empty();

        List<String> stops = new ArrayList<>();
        double km = 0;
        int previous = source;
        for (int vertex : bfs.pathTo(target)) {
            stops.add(map.nameOf(vertex));
            if (vertex != previous) km += map.roadLength(previous, vertex);
            previous = vertex;
        }
        return Optional.of(new Route(stops, km));
    }
}
