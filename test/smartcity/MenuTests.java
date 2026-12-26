package smartcity;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import smartcity.app.ConsoleMenu;

/** Types a whole session into the menu and checks what is printed. */
final class MenuTests {
    private MenuTests() { }

    private static String session(String... lines) {
        ByteArrayOutputStream screen = new ByteArrayOutputStream();
        byte[] keys = (String.join("\n", lines) + "\n").getBytes(StandardCharsets.UTF_8);
        new ConsoleMenu(new ByteArrayInputStream(keys), new PrintStream(screen, true)).run("data/riverton.csv");
        return screen.toString();
    }

    private static void shows(String screen, String text) {
        if (!screen.contains(text)) throw new AssertionError("not shown: " + text + "\n" + screen);
    }

    static void run() {
        Check.test("menu: adding a road opens a route, removing it closes the route", () -> {
            String screen = session("4", "Airport", "New Suburb",
                    "6", "tech park", "26", "2,5", "y", "4", "Airport", "New Suburb",
                    "7", "Tech Park", "New Suburb", "y", "4", "Airport", "New Suburb", "0");
            shows(screen, "Airport -> Tech Park -> New Suburb");
            shows(screen, "7.0 km, 2 road segment(s)");
            shows(screen, "Removed 2 one-way road(s).");
            Check.equal(3, screen.split("No route exists", -1).length);
        });
        Check.test("menu: wrong input gives a message and the program goes on", () -> {
            String screen = session("9", "abc", "", "4", "Atlantis", "4", "99",
                    "6", "1", "2", "far", "6", "1", "3", "1", "maybe", "7", "1", "15", "n", "7", "1", "15", "n",
                    "1", "missing.csv", "1", "bad\0name", "2", "0");
            shows(screen, "Please enter a number from 0 to 8.");
            shows(screen, "Error: Unknown location: Atlantis");
            shows(screen, "Error: Unknown location: 99");
            shows(screen, "Error: Not a number: far");
            shows(screen, "Error: Please answer y or n");
            shows(screen, "Removed 1 one-way road(s).");
            shows(screen, "There is no such road.");
            shows(screen, "Error: File not found: missing.csv");
            shows(screen, "Error: Not a valid file name");
            shows(screen, "26 locations.");       // the old map is still loaded
            shows(screen, "Goodbye.");
        });
        Check.test("menu: end of input exits cleanly", () -> shows(session("4", "Airport"), "Goodbye."));
    }
}
