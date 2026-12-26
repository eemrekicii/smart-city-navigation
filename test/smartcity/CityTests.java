package smartcity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import smartcity.io.CityMapFile;
import smartcity.model.CityMap;
import smartcity.model.Road;
import smartcity.route.Route;
import smartcity.route.RoutePlanner;
import smartcity.tools.MapGenerator;

final class CityTests {
    private static final Path RIVERTON = Path.of("data", "riverton.csv");

    private CityTests() { }

    /** A -> C directly costs 10; the detour A -> B -> C costs 5. D has no roads. */
    private static CityMap triangle() {
        CityMap map = new CityMap();
        for (String name : List.of("A", "B", "C", "D")) map.addLocation(name);
        map.addRoad("A", "C", 10);
        map.addRoad("A", "B", 2);
        map.addRoad("B", "C", 3);
        return map;
    }

    private static CityMap parse(String text) throws IOException {
        Path file = Files.createTempFile("city", ".csv");
        try {
            Files.writeString(file, text);
            return CityMapFile.load(file);
        } finally {
            Files.delete(file);
        }
    }

    static void run() {
        Check.test("Dijkstra takes the shorter detour, BFS the direct road", () -> {
            RoutePlanner planner = new RoutePlanner(triangle());
            Check.equal(new Route(List.of("A", "B", "C"), 5), planner.shortestRoute("A", "C").get());
            Check.equal(new Route(List.of("A", "C"), 10), planner.fewestRoadsRoute("A", "C").get());
        });
        Check.test("start equals destination: route of 0 km and 0 segments", () -> {
            RoutePlanner planner = new RoutePlanner(triangle());
            for (Route route : List.of(planner.shortestRoute("A", "A").get(), planner.fewestRoadsRoute("A", "A").get())) {
                Check.equal(List.of("A"), route.stops());
                Check.equal(0, route.segments());
                Check.close(0, route.km());
            }
        });
        Check.test("disconnected location and one-way roads: no route", () -> {
            RoutePlanner planner = new RoutePlanner(triangle());
            Check.equal(true, planner.shortestRoute("A", "D").isEmpty());
            Check.equal(true, planner.fewestRoadsRoute("A", "D").isEmpty());
            Check.equal(true, planner.shortestRoute("C", "A").isEmpty());
            Check.equal(true, planner.fewestRoadsRoute("C", "A").isEmpty());
        });
        Check.test("routes are recomputed after removing and adding roads", () -> {
            CityMap map = triangle();
            RoutePlanner planner = new RoutePlanner(map);
            planner.shortestRoute("A", "C");
            Check.equal(true, map.removeRoad("B", "C"));
            Check.close(10, planner.shortestRoute("A", "C").get().km());
            Check.equal(false, map.removeRoad("B", "C"));
            Check.equal(true, map.removeRoad("A", "C"));
            Check.equal(true, planner.shortestRoute("A", "C").isEmpty());
            map.addRoad("B", "C", 1);
            Check.close(3, planner.shortestRoute("A", "C").get().km());
            map.addLocation("E");
            map.addTwoWayRoad("C", "E", 1);
            Check.close(4, planner.shortestRoute("A", "E").get().km());
        });
        Check.test("names ignore case and spaces, also with a Turkish locale", () -> {
            Locale before = Locale.getDefault();
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            try {
                CityMap map = new CityMap();
                map.addLocation(" CITY HALL ");
                Check.equal(0, map.vertexOf("city hall"));
                Check.equal("CITY HALL", map.nameOf(0));
            } finally {
                Locale.setDefault(before);
            }
        });
        Check.test("invalid locations and roads are rejected, map unchanged", () -> {
            CityMap map = triangle();
            Class<IllegalArgumentException> error = IllegalArgumentException.class;
            Check.fails(error, () -> map.addLocation("  "));
            Check.fails(error, () -> map.addLocation("a"));
            Check.fails(error, () -> map.addLocation("X,Y"));
            Check.fails(error, () -> map.vertexOf("Atlantis"));
            Check.fails(error, () -> map.addRoad("A", "Atlantis", 1));
            Check.fails(error, () -> map.addRoad("A", "A", 1));
            Check.fails(error, () -> map.addRoad("A", "B", 7));
            for (double km : new double[] {0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
                Check.fails(error, () -> map.addRoad("A", "D", km));
            }
            Check.fails(error, () -> map.addTwoWayRoad("B", "A", 1));   // A -> B exists already
            Check.equal(4, map.locationCount());
            Check.equal(3, map.roadCount());
        });
        Check.test("sample city meets the minimum size, New Suburb is unreachable", () -> {
            CityMap map = CityMapFile.load(RIVERTON);
            Check.equal(26, map.locationCount());
            Check.equal(true, map.roadCount() >= 35);
            RoutePlanner planner = new RoutePlanner(map);
            Check.equal(true, planner.shortestRoute("Airport", "New Suburb").isEmpty());
            for (int v = 0; v < map.locationCount(); v++) {
                String name = map.nameOf(v);
                if (!name.equals("New Suburb")) Check.equal(true, planner.shortestRoute("Airport", name).isPresent());
            }
        });
        Check.test("file errors name the line; comments and byte order mark are fine", () -> {
            Check.equal(1, parse("\uFEFF# hello\n\nLOCATION,A\n").locationCount());
            for (String bad : List.of("ROAD,A,B,1,ONEWAY", "ROAD,A,A,1,ONEWAY", "LOCATION,A", "nonsense",
                    "LOCATION,B\nROAD,A,B,x,ONEWAY", "LOCATION,B\nROAD,A,B,1,MAYBE")) {
                try {
                    parse("LOCATION,A\n" + bad);
                } catch (IOException problem) {
                    int line = 1 + bad.split("\n").length;
                    Check.equal(true, problem.getMessage().startsWith("Line " + line + ":"));
                    continue;
                }
                throw new AssertionError("accepted: " + bad);
            }
            Check.fails(IOException.class, () -> parse(""));
            Check.fails(IOException.class, () -> CityMapFile.load(Path.of("no-such-file.csv")));
        });
        Check.test("generated city is repeatable and survives save and load", () -> {
            CityMap map = MapGenerator.generate(50, 200, 7);
            Path file = Files.createTempFile("city", ".csv");
            try {
                CityMapFile.save(map, file);
                CityMap copy = CityMapFile.load(file);
                Check.equal(roads(map), roads(copy));
                Check.equal(roads(map), roads(MapGenerator.generate(50, 200, 7)));
                Check.equal(200, copy.roadCount());
            } finally {
                Files.delete(file);
            }
        });
        Check.test("on 1000 generated pairs Dijkstra is never longer, BFS never has more roads", () -> {
            CityMap map = MapGenerator.generate(100, 400, 3);
            RoutePlanner planner = new RoutePlanner(map);
            for (int i = 0; i < 1000; i++) {
                String from = "L" + i % 100;
                String to = "L" + (i * 37 + i / 100) % 100;
                Route dijkstra = planner.shortestRoute(from, to).get();
                Route bfs = planner.fewestRoadsRoute(from, to).get();
                Check.equal(true, dijkstra.km() <= bfs.km() + 1e-9);
                Check.equal(true, bfs.segments() <= dijkstra.segments());
            }
        });
    }

    private static List<Road> roads(CityMap map) {
        List<Road> list = new java.util.ArrayList<>();
        map.roads().forEach(list::add);
        return list;
    }
}
