package smartcity.io;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import smartcity.model.CityMap;
import smartcity.model.Road;

/**
 * Reads and writes city maps as text. Blank lines and lines starting with # are ignored:
 * <pre>
 * LOCATION,name
 * ROAD,from,to,km,ONEWAY|TWOWAY
 * </pre>
 */
public final class CityMapFile {
    private CityMapFile() { }

    /** @throws IOException if the file cannot be read or a line is wrong (the message names the line) */
    public static CityMap load(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        CityMap map = new CityMap();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).replace("\uFEFF", "").trim();    // some Windows editors add this mark
            if (line.isEmpty() || line.startsWith("#")) continue;
            try {
                readLine(map, line.split(",", -1));
            } catch (IllegalArgumentException problem) {
                throw new IOException("Line " + (i + 1) + ": " + problem.getMessage(), problem);
            }
        }
        if (map.locationCount() == 0) throw new IOException("The file contains no locations");
        return map;
    }

    private static void readLine(CityMap map, String[] fields) {
        String type = fields[0].trim();
        if (type.equals("LOCATION") && fields.length == 2) {
            map.addLocation(fields[1]);
        } else if (type.equals("ROAD") && fields.length == 5) {
            double km = parseKm(fields[3]);
            switch (fields[4].trim()) {
                case "ONEWAY" -> map.addRoad(fields[1], fields[2], km);
                case "TWOWAY" -> map.addTwoWayRoad(fields[1], fields[2], km);
                default -> throw new IllegalArgumentException("Expected ONEWAY or TWOWAY, found: " + fields[4].trim());
            }
        } else {
            throw new IllegalArgumentException("Expected LOCATION,name or ROAD,from,to,km,ONEWAY|TWOWAY");
        }
    }

    private static double parseKm(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException problem) {
            throw new IllegalArgumentException("Not a number: " + text.trim());
        }
    }

    public static void save(CityMap map, Path file) throws IOException {
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(file, StandardCharsets.UTF_8))) {
            for (int v = 0; v < map.locationCount(); v++) out.println("LOCATION," + map.nameOf(v));
            for (Road road : map.roads()) {
                out.println("ROAD," + road.from() + "," + road.to() + "," + road.km() + ",ONEWAY");
            }
            if (out.checkError()) throw new IOException("Could not write " + file);
        }
    }
}
