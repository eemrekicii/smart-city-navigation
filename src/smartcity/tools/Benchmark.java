package smartcity.tools;

import edu.princeton.cs.algs4.BreadthFirstDirectedPaths;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.DijkstraSP;
import edu.princeton.cs.algs4.EdgeWeightedDigraph;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import smartcity.core.DijkstraShortestPaths;
import smartcity.io.CityMapFile;
import smartcity.model.CityMap;
import smartcity.route.Route;
import smartcity.route.RoutePlanner;

/** Measures running times on growing cities and compares the quality of the routes. */
public final class Benchmark {
    private static final int FIRST_SIZE = 1_000;
    private static final int ROADS_PER_LOCATION = 4;
    private static final int RUNS = 21;
    private static final long SEED = 42;

    private Benchmark() { }

    /** Doubles the city from 1000 locations up to the given size. Times are medians in milliseconds. */
    public static void run(PrintStream out, int largestSize) {
        CityMap warmUp = MapGenerator.generate(FIRST_SIZE, FIRST_SIZE * ROADS_PER_LOCATION, SEED);
        for (int i = 0; i < 20; i++) measure(warmUp);       // lets Java optimise the code first

        out.println("Median of " + RUNS + " runs from different start locations, in milliseconds");
        out.printf("%9s %9s %10s %14s %15s%n", "V", "E", "BFS", "Own Dijkstra", "algs4 Dijkstra");
        for (int v = FIRST_SIZE; v <= largestSize; v *= 2) {
            CityMap map = MapGenerator.generate(v, v * ROADS_PER_LOCATION, SEED);
            double[] ms = measure(map);
            out.printf(Locale.ROOT, "%9d %9d %10.3f %14.3f %15.3f%n", v, map.roadCount(), ms[0], ms[1], ms[2]);
        }
    }

    /** Every run is a complete search from one start location to all others. */
    private static double[] measure(CityMap map) {
        Digraph unweighted = map.unweightedGraph();
        EdgeWeightedDigraph weighted = map.weightedGraph();
        double[][] times = new double[3][RUNS];
        for (int run = 0; run < RUNS; run++) {
            int source = (int) ((long) run * map.locationCount() / RUNS);
            times[0][run] = time(() -> new BreadthFirstDirectedPaths(unweighted, source));
            times[1][run] = time(() -> new DijkstraShortestPaths(weighted, source));
            times[2][run] = time(() -> new DijkstraSP(weighted, source));
        }
        double[] medians = new double[3];
        for (int i = 0; i < 3; i++) {
            Arrays.sort(times[i]);
            medians[i] = times[i][RUNS / 2];
        }
        return medians;
    }

    private static double time(Runnable work) {
        long start = System.nanoTime();
        work.run();
        return (System.nanoTime() - start) / 1e6;
    }

    /** Compares both routes for every ordered pair of different locations. */
    static void compareRoutes(PrintStream out, String title, CityMap map) {
        RoutePlanner planner = new RoutePlanner(map);
        int pairs = 0;
        int longer = 0;
        double extraPercent = 0;
        for (int from = 0; from < map.locationCount(); from++) {
            for (int to = 0; to < map.locationCount(); to++) {
                if (from == to) continue;
                var dijkstra = planner.shortestRoute(map.nameOf(from), map.nameOf(to));
                if (dijkstra.isEmpty()) continue;
                Route bfs = planner.fewestRoadsRoute(map.nameOf(from), map.nameOf(to)).orElseThrow();
                pairs++;
                double extra = bfs.km() - dijkstra.get().km();
                if (extra > 1e-9) {
                    longer++;
                    extraPercent += 100 * extra / dijkstra.get().km();
                }
            }
        }
        out.printf(Locale.ROOT, "%s: %d reachable pairs, BFS route longer for %d (%.1f%%), on average %.1f%% longer in those cases%n",
                title, pairs, longer, 100.0 * longer / pairs, longer == 0 ? 0 : extraPercent / longer);
    }

    public static void main(String[] args) throws IOException {
        run(System.out, 128_000);
        System.out.println();
        compareRoutes(System.out, "Riverton", CityMapFile.load(Path.of("data", "riverton.csv")));
        compareRoutes(System.out, "Generated city (V=200, E=800)", MapGenerator.generate(200, 800, SEED));
    }
}
