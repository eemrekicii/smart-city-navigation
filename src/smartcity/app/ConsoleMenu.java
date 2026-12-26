package smartcity.app;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;
import smartcity.io.CityMapFile;
import smartcity.model.CityMap;
import smartcity.model.Road;
import smartcity.route.Route;
import smartcity.route.RoutePlanner;
import smartcity.tools.Benchmark;

/** The text menu. It only reads input and prints results; the work is done by the other classes. */
public class ConsoleMenu {
    private final Scanner in;
    private final PrintStream out;
    private CityMap map = new CityMap();

    public ConsoleMenu(InputStream in, PrintStream out) {
        this.in = new Scanner(in);
        this.out = out;
    }

    public void run(String firstFile) {
        out.println("=== Smart City Navigation System ===");
        try {
            load(firstFile);
        } catch (IOException problem) {
            out.println("Error: could not load the map. " + describe(problem));
        }
        try {
            while (true) {
                printMenu();
                String choice = ask("Choice: ");
                if (choice.equals("0")) break;
                execute(choice);
            }
        } catch (NoSuchElementException endOfInput) {
            out.println();
        }
        out.println("Goodbye.");
    }

    private void printMenu() {
        out.println();
        out.println(" 1  Load a city map from a file");
        out.println(" 2  List all locations");
        out.println(" 3  Show roads leaving a location");
        out.println(" 4  Find the shortest route");
        out.println(" 5  Compare Dijkstra and BFS");
        out.println(" 6  Add a road");
        out.println(" 7  Remove a road");
        out.println(" 8  Run the speed test");
        out.println(" 0  Exit");
    }

    private void execute(String choice) {
        try {
            switch (choice) {
                case "1" -> load(ask("File: "));
                case "2" -> listLocations();
                case "3" -> showRoads();
                case "4" -> findRoute();
                case "5" -> compare();
                case "6" -> addRoad();
                case "7" -> removeRoad();
                case "8" -> Benchmark.run(out, 16_000);
                default -> out.println("Please enter a number from 0 to 8.");
            }
        } catch (IllegalArgumentException | IOException problem) {
            out.println("Error: " + describe(problem));
        }
    }

    private void load(String file) throws IOException {
        try {
            map = CityMapFile.load(Path.of(file));      // on failure the old map stays
        } catch (InvalidPathException problem) {
            throw new IOException("Not a valid file name: " + file, problem);
        }
        out.println("Loaded " + file + ": " + map.locationCount() + " locations, " + map.roadCount() + " one-way roads.");
    }

    private void listLocations() {
        for (int v = 0; v < map.locationCount(); v++) {
            out.printf("%4d  %s%n", v + 1, map.nameOf(v));
        }
        out.println(map.locationCount() + " locations. You can type a name or its number.");
    }

    private void showRoads() {
        String from = askLocation("Location: ");
        int count = 0;
        for (Road road : map.roadsFrom(from)) {
            out.printf(Locale.ROOT, "  -> %-20s %6.1f km%n", road.to(), road.km());
            count++;
        }
        out.println(count == 0 ? "No roads leave " + from + "." : count + " road(s) leave " + from + ".");
    }

    private void findRoute() {
        String from = askLocation("From: ");
        String to = askLocation("To: ");
        print("Shortest route", new RoutePlanner(map).shortestRoute(from, to));
    }

    private void compare() {
        String from = askLocation("From: ");
        String to = askLocation("To: ");
        RoutePlanner planner = new RoutePlanner(map);
        Optional<Route> dijkstra = planner.shortestRoute(from, to);
        Optional<Route> bfs = planner.fewestRoadsRoute(from, to);
        print("Dijkstra (smallest distance)", dijkstra);
        print("BFS (fewest road segments)", bfs);
        if (dijkstra.isEmpty() || bfs.isEmpty()) return;

        double extra = bfs.get().km() - dijkstra.get().km();
        if (extra < 1e-9) {
            out.println("Both routes have the same length.");
        } else {
            out.printf(Locale.ROOT, "The BFS route is %.1f km longer with %d fewer segment(s): BFS ignores road lengths.%n",
                    extra, dijkstra.get().segments() - bfs.get().segments());
        }
    }

    private void addRoad() {
        String from = askLocation("From: ");
        String to = askLocation("To: ");
        double km = askKm();
        if (askYesNo("Both directions? (y/n): ")) map.addTwoWayRoad(from, to, km);
        else map.addRoad(from, to, km);
        out.println("Road added. New routes will use it.");
    }

    private void removeRoad() {
        String from = askLocation("From: ");
        String to = askLocation("To: ");
        boolean both = askYesNo("Both directions? (y/n): ");
        int removed = map.removeRoad(from, to) ? 1 : 0;
        if (both && map.removeRoad(to, from)) removed++;
        out.println(removed == 0 ? "There is no such road." : "Removed " + removed + " one-way road(s).");
    }

    private void print(String title, Optional<Route> found) {
        out.println(title + ":");
        if (found.isEmpty()) {
            out.println("  No route exists.");
            return;
        }
        Route route = found.get();
        out.println("  " + String.join(" -> ", route.stops()));
        out.printf(Locale.ROOT, "  %.1f km, %d road segment(s)%n", route.km(), route.segments());
    }

    private String ask(String prompt) {
        out.print(prompt);
        out.flush();
        return in.nextLine().trim();
    }

    /** Accepts a name or a number from the location list and returns the proper name. */
    private String askLocation(String prompt) {
        String text = ask(prompt);
        if (!map.hasLocation(text) && text.matches("\\d{1,9}")) {
            int number = Integer.parseInt(text);
            if (number >= 1 && number <= map.locationCount()) return map.nameOf(number - 1);
        }
        return map.nameOf(map.vertexOf(text));
    }

    private double askKm() {
        String text = ask("Length in km: ");
        try {
            return Double.parseDouble(text.replace(',', '.'));      // 1,5 and 1.5 are both fine
        } catch (NumberFormatException problem) {
            throw new IllegalArgumentException("Not a number: " + text);
        }
    }

    private boolean askYesNo(String prompt) {
        String text = ask(prompt).toLowerCase(Locale.ROOT);
        if (text.equals("y") || text.equals("yes")) return true;
        if (text.equals("n") || text.equals("no")) return false;
        throw new IllegalArgumentException("Please answer y or n");
    }

    private static String describe(Exception problem) {
        if (problem instanceof java.nio.file.NoSuchFileException) return "File not found: " + problem.getMessage();
        if (problem instanceof java.nio.charset.CharacterCodingException) return "The file is not UTF-8 text";
        return problem.getMessage();
    }
}
