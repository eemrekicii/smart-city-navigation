package smartcity.tools;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Random;
import smartcity.io.CityMapFile;
import smartcity.model.CityMap;

/** Creates random cities of any size. The same seed always gives the same city. */
public final class MapGenerator {
    private MapGenerator() { }

    /**
     * First builds a one-way ring road, so every location can reach every other one, and then
     * adds random one-way roads until there are {@code roads}. Lengths are 0.5 to 10.0 km.
     */
    public static CityMap generate(int locations, int roads, long seed) {
        if (locations < 2) throw new IllegalArgumentException("At least 2 locations are needed");
        if (roads < locations || roads > (long) locations * (locations - 1) / 2) {
            throw new IllegalArgumentException("Roads must be between V and V(V-1)/2");
        }
        Random random = new Random(seed);
        CityMap map = new CityMap();
        for (int i = 0; i < locations; i++) map.addLocation("L" + i);
        for (int i = 0; i < locations; i++) {
            map.addRoad("L" + i, "L" + (i + 1) % locations, randomKm(random));
        }
        while (map.roadCount() < roads) {
            int from = random.nextInt(locations);
            int to = random.nextInt(locations);
            if (from == to || map.hasRoad("L" + from, "L" + to)) continue;
            map.addRoad("L" + from, "L" + to, randomKm(random));
        }
        return map;
    }

    private static double randomKm(Random random) {
        return (5 + random.nextInt(96)) / 10.0;
    }

    public static void main(String[] args) {
        try {
            if (args.length != 4) throw new IllegalArgumentException("Wrong number of arguments");
            CityMap map = generate(Integer.parseInt(args[0]), Integer.parseInt(args[1]), Long.parseLong(args[2]));
            CityMapFile.save(map, Path.of(args[3]));
            System.out.println("Wrote " + map.locationCount() + " locations and " + map.roadCount() + " roads to " + args[3]);
        } catch (IllegalArgumentException | IOException problem) {
            System.err.println("Error: " + problem.getMessage());
            System.err.println("Usage: MapGenerator <locations> <roads> <seed> <file>");
            System.exit(1);
        }
    }
}
