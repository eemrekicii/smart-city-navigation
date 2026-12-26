package smartcity.app;

public final class Main {
    private Main() { }

    /** Optional argument: the map file to load first. */
    public static void main(String[] args) {
        String file = args.length > 0 ? args[0] : "data/riverton.csv";
        new ConsoleMenu(System.in, System.out).run(file);
    }
}
